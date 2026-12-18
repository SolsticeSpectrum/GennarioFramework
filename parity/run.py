#!/usr/bin/env python3
"""Runs the same framework calls on paper and fabric and diffs the results.

usage: parity/run.py <paper server dir> <fabric server dir>
Both are prepared servers with the eula accepted: paper.jar in one, fabric-server-launch.jar with fabric-api and
polymer in mods/ in the other. JAVA21, JAVA25 point at the jdks, BOT_CP runs the client (class Bot: host port name log),
JACOCO is the agent jar for coverage (optional). ONLY=paper|fabric reruns one side.
FEATURES=1 ONLY=fabric runs the behaviour checks, worldedit must be in mods/.
"""
import os
import queue
import shutil
import subprocess
import sys
import threading
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "parity/out"
JAVA21, JAVA25, BOT_CP = os.environ["JAVA21"], os.environ["JAVA25"], os.environ["BOT_CP"]


def sh(cmd, cwd, java):
    subprocess.run([str(c) for c in cmd], cwd=cwd, env={**os.environ, "JAVA_HOME": java}, check=True)


def build():
    shutil.rmtree(OUT, ignore_errors=True)
    (OUT / "classes").mkdir(parents=True)
    sh(["mvn", "-q", "package", "-DskipTests", "dependency:build-classpath", f"-Dmdep.outputFile={OUT}/cp.txt"], ROOT, JAVA21)
    framework = ROOT / "target/GennarioFramework-1.4.0-dev1.jar"
    sh([f"{JAVA21}/bin/javac", "-nowarn", "-d", OUT / "classes", "-cp", f"{framework}:{(OUT / 'cp.txt').read_text()}",
        ROOT / "parity/shared/Shared.java", ROOT / "parity/shared/Sweep.java", ROOT / "parity/paper/PaperProbe.java"],
       ROOT, JAVA21)
    shutil.copy(ROOT / "parity/paper/plugin.yml", OUT / "classes")
    sh([f"{JAVA21}/bin/jar", "-cf", OUT / "probe.jar", "-C", OUT / "classes", "."], ROOT, JAVA21)
    sh(["./gradlew", "-q", "--max-workers=2", "build", "probeJar"], ROOT / "fabric", JAVA25)
    return framework


def run(side, server, jar):
    log = open(OUT / f"{side}.log", "w", buffering=1)
    agent = os.environ.get("JACOCO")
    cmd = [f"{JAVA25}/bin/java", "-Xmx2G", f"-Dsweep.from={os.environ.get('SWEEP_FROM', '')}",
           f"-Dprobe.features={str('FEATURES' in os.environ).lower()}", f"-Dprobe.cases={ROOT}/parity/cases.yml", f"-Dprobe.out={OUT}/{side}.tsv"]
    if agent:
        cmd.append(f"-javaagent:{agent}=destfile={OUT}/{side}.exec,includes=cz.gennario.*,classdumpdir={OUT}/{side}-classes")
    port = next(line.split("=")[1] for line in (server / "server.properties").read_text().split() if line.startswith("server-port="))
    process = subprocess.Popen(cmd + ["-jar", jar, "nogui"], cwd=server, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                               stderr=subprocess.STDOUT, text=True)
    lines = queue.Queue()

    def read():
        for line in process.stdout:
            log.write(line)
            lines.put(line)

    threading.Thread(target=read, daemon=True).start()
    bots = []
    try:
        end = time.monotonic() + 180
        while "Done (" not in lines.get(timeout=max(0.1, end - time.monotonic())):
            pass
        def join(name="A"):
            return subprocess.Popen([f"{JAVA25}/bin/java", "-cp", BOT_CP, "Bot", "127.0.0.1", port, name,
                                     str(OUT / f"{side}.packets.{name}{len(bots)}")],
                                    stdin=subprocess.PIPE, stdout=open(OUT / f"{side}.bot.{name}", "a"))

        bots.append(join())
        while "joined the game" not in lines.get(timeout=60):
            pass
        process.stdin.write("op A\n")
        process.stdin.flush()
        if "FEATURES" in os.environ:
            bots.append(join("B"))
        # calls with nonsense arguments can get the player dropped, the sweep needs one to go on
        end = time.monotonic() + 900
        while process.poll() is None and time.monotonic() < end:
            try:
                line = lines.get(timeout=1)
            except queue.Empty:
                continue
            if "lost connection" in line and "Server closed" not in line:
                bots[-1].kill()
                bots.append(join())
        process.wait(10)
    finally:
        for p in (process, *bots):
            if p and p.poll() is None:
                p.kill()
                p.wait(30)


if __name__ == "__main__":
    paper, fabric = Path(sys.argv[1]), Path(sys.argv[2])
    only = os.environ.get("ONLY")
    # ONLY=paper or fabric reruns one side against the last build
    framework = ROOT / "target/GennarioFramework-1.4.0-dev1.jar" if only else build()
    if only != "fabric":
        (paper / "plugins").mkdir(exist_ok=True)
        for jar in (framework, OUT / "probe.jar"):
            shutil.copy(jar, paper / "plugins")
        run("paper", paper, "paper.jar")
    if only != "paper":
        for jar in (ROOT / "fabric/build/libs/gennarioframework-fabric-1.4.0-dev1.jar", ROOT / "fabric/build/probe/probe.jar"):
            shutil.copy(jar, fabric / "mods")
        run("fabric", fabric, "fabric-server-launch.jar")
    if "FEATURES" in os.environ:
        checks = (OUT / "fabric.tsv.features").read_text().splitlines()
        print(*checks, sep="\n")
        sys.exit(any(c.startswith("FAIL") for c in checks))
    failed = False
    for name in ("tsv", "tsv.api"):
        results = [OUT / f"{side}.{name}" for side in ("paper", "fabric")]
        if not all(r.exists() for r in results):
            sys.exit(f"no {name} results, see {OUT}/*.log")
        failed |= subprocess.run(["diff", *results], stdout=open(OUT / f"{name}.diff", "w")).returncode != 0
        print(name, *[len(r.read_text().splitlines()) for r in results], "results")
    sys.exit(1 if failed else 0)

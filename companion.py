"""Game Helper's optional, per-user desktop monitor."""
import csv
import ipaddress
import json
import os
import re
from pathlib import Path
import shutil
import socket
import subprocess
import sys
import time

PACKAGE = "dk.qlerup.gamehelper"
WINDOWS = os.name == "nt"
ROOT = Path(__file__).resolve().parent


def running():
    if WINDOWS:
        proc = subprocess.run([str(Path(os.environ["SystemRoot"]) / "System32/tasklist.exe"), "/fo", "csv", "/nh"],
                              capture_output=True, timeout=12, creationflags=subprocess.CREATE_NO_WINDOW)
        if proc.returncode:
            raise OSError("Could not read the process list.")
        return {row[0].casefold() for row in csv.reader(proc.stdout.decode("mbcs", "replace").splitlines()) if row}
    names = set()
    for entry in Path("/proc").iterdir():
        if entry.name.isdigit():
            try:
                names.add((entry / "comm").read_text(errors="replace").rstrip("\n").casefold())
            except OSError:
                continue
    return names


def target():
    if WINDOWS:
        prefs = Path(os.environ["LOCALAPPDATA"]) / "UltraBar Studio/preferences.json"
    else:
        prefs = Path(os.environ.get("XDG_DATA_HOME") or Path.home()/".local/share") / "ultrabar-studio/preferences.json"
    address, _, port = json.loads(prefs.read_text(encoding="utf-8"))["target"].partition(":")
    ip = ipaddress.IPv4Address(address)
    port = int(port or "5555")
    if not ip.is_private or ip.is_loopback or ip.is_unspecified or ip.is_multicast or not 1 <= port <= 65535:
        raise ValueError("Invalid Core address in Studio.")
    return f"{ip}:{port}"


def adb(*args):
    exe = shutil.which("adb")
    if WINDOWS:
        bundled = Path(os.environ["LOCALAPPDATA"])/"Programs/UltraBar Studio/_internal/platform-tools/adb.exe"
        if bundled.is_file():
            exe = str(bundled)
    if not exe:
        raise OSError("Install Studio or Android platform-tools.")
    proc = subprocess.run([exe, *args], capture_output=True, timeout=10,
                          creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))
    return proc.returncode, proc.stdout.decode("utf-8", "replace").strip()


def monitor():
    games = json.loads((ROOT / "assets/studio-games.json").read_text(encoding="utf-8"))
    shown = None
    while True:
        try:
            names = running()
            active = [key for key, exe in games.items() if exe.casefold() in names]
            if not active:
                if shown:
                    rc, reply = adb("-s", shown[0], "shell", "am", "broadcast", "-n",
                                    PACKAGE + "/.GameCheckReceiver", "-a", PACKAGE + ".STOPPED")
                    if not rc:
                        shown = None
            else:
                device = target()
                rc, state = adb("-s", device, "get-state")
                if rc or state != "device":
                    shown = None
                    adb("connect", device)
                rc, model = adb("-s", device, "shell", "getprop", "ro.product.model")
                if not rc and model == "CB01":
                    # Preserve the selected session while that game is eligible.
                    if shown and shown[0] == device and shown[1] in active:
                        active.remove(shown[1])
                        active.insert(0, shown[1])
                    for game in active:
                        rc, reply = adb("-s", device, "shell", "am", "broadcast",
                                        "--include-stopped-packages", "-n", PACKAGE + "/.GameCheckReceiver",
                                        "--es", "studio_game", game)
                        if not rc and re.search(r"^Broadcast completed: result=18$", reply, re.MULTILINE):
                            shown = (device, game)
                            break
                        if rc or not re.search(r"^Broadcast completed: result=17$", reply, re.MULTILINE):
                            continue
                        if shown != (device, game):
                            rc, reply = adb("-s", device, "shell", "am", "start", "-W", "-n",
                                            PACKAGE + "/.GuideActivity", "--es", "studio_game", game)
                            if not rc and "Status: ok" in reply and "Error" not in reply:
                                shown = (device, game)
                        break
                    else:
                        shown = None
        except (OSError, ValueError, KeyError, subprocess.TimeoutExpired):
            pass
        time.sleep(5)


if __name__ == "__main__":
    # A local instance guard keeps a second login/manual start from raising the guide again.
    with socket.socket() as guard:
        try:
            guard.bind(("127.0.0.1", 48379))
        except OSError:
            sys.exit(0)
        monitor()

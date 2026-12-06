#!/bin/sh
set -eu
cd "$(dirname "$0")"
dir="$HOME/.local/share/ultrabar-game-helper"
config="${XDG_CONFIG_HOME:-$HOME/.config}/autostart"
mkdir -p "$dir/assets" "$config"
install -m 644 companion.py "$dir/companion.py"
install -m 644 assets/studio-games.json "$dir/assets/studio-games.json"
# Desktop Exec quoting is different from shell quoting.
python3 - "$dir/companion.py" "$config/ultrabar-game-helper.desktop" <<'PY'
from pathlib import Path
import sys
path=sys.argv[1].replace('\\','\\\\').replace('"','\\"').replace('$','\\$').replace(chr(96),'\\'+chr(96)).replace('%','%%')
Path(sys.argv[2]).write_text('[Desktop Entry]\nType=Application\nName=UltraBar Game Helper\nExec=/usr/bin/python3 "'+path.replace('\\','\\\\')+'"\nTerminal=false\n')
PY
nohup /usr/bin/python3 "$dir/companion.py" >/dev/null 2>&1 </dev/null &

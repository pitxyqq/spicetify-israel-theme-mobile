#!/usr/bin/env bash
# Runs the patched stand-in on the connected emulator, films it, and checks that the bass was heard.
set -uo pipefail
cd "$(dirname "$0")/../build"
mkdir -p shots
app=com.spotify.music
home="$app/.SpotifyMainActivity"

# Software rendering can't keep up with a phone's full resolution, and then the sound stutters too.
adb shell wm size 480x1066
adb shell wm density 186
adb shell settings put global hide_error_dialogs 1
adb shell svc wifi disable
sleep 60 # let the freshly booted system settle

adb install -r -g harness-patched.apk || exit 1
adb shell setprop log.tag.IsraelCinema DEBUG
adb logcat -c

read -r width height < <(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1 | tr x ' ')
shot() { adb exec-out screencap -p > "shots/$1.png"; }

volume() { adb shell cmd media_session volume --stream 3 --set "$1" > /dev/null; }
heard() { adb logcat -d | grep -c 'IsraelCinema: hit level'; }

# The film holds the opening titles, the beat, its break at 22 s and the drop at 27 s.
adb shell "screenrecord --time-limit 40 --bit-rate 8000000 /sdcard/run.mp4" &
film=$!
sleep 1
adb shell am start -n "$home" --es palette blue
sleep 8; shot 1-home
wait $film
adb pull /sdcard/run.mp4 shots/run.mp4
ffmpeg -v error -i shots/run.mp4 -vf "fps=5,scale=180:-1,tile=20x10" -frames:v 1 shots/film.png
adb shell input tap $((width - 12)) $((height * 45 / 100))
sleep 4; shot 3-hub
adb shell input swipe $((width / 2)) $((height * 80 / 100)) $((width / 2)) $((height * 35 / 100)) 1200
sleep 3; shot 4-hub-controls
adb shell input keyevent KEYCODE_BACK
middle=$(heard)
echo "$middle hits at the default volume"
for palette in gold ivory; do
    adb shell am force-stop "$app"
    if [ "$palette" = gold ]; then volume 15; else volume 2; fi
    adb shell am start -n "$home" --es palette "$palette"
    sleep 8; shot "5-$palette"
    sleep 12
    echo "$(heard) hits in all after $palette"
done

adb logcat -d > shots/logcat.txt
grep -E 'IsraelCinema|AndroidRuntime' shots/logcat.txt | tail -60
hits=$(grep -c 'IsraelCinema: hit level' shots/logcat.txt)
drops=$(grep -c 'IsraelCinema: hit level.*drop' shots/logcat.txt)
echo "$hits hits heard, $drops drops"
if grep -q 'FATAL EXCEPTION' shots/logcat.txt; then echo "The app crashed"; exit 1; fi
if grep -qE 'W IsraelCinema' shots/logcat.txt; then echo "Israel Cinema logged a problem"; exit 1; fi
if [ "$hits" -lt 20 ]; then echo "Too few hits"; exit 1; fi

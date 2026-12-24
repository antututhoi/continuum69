set -u; mkdir -p o
adb() { timeout 90 "$(type -P adb)" "$@" </dev/null; }
adb shell settings put global hide_error_dialogs 1; sleep 45; A=$(find dl -name '*.apk' | head -1); AAPT=$(ls -d $ANDROID_HOME/build-tools/*/ | sort -V | tail -1)aapt
PKG=$($AAPT dump badging $A | sed -n "s/^package: name='\([^']*\)'.*/\1/p"); echo "PKG $PKG"
timeout 300 $(type -P adb) install -r -g $A; adb logcat -c
n=0; shot() { n=$((n+1)); f=o/$(printf %02d $n)_$1; adb exec-out screencap -p > $f.png; ffmpeg -loglevel error -y -i $f.png -vf scale=420:-1 -q:v 5 $f.jpg; echo "IMG $(basename $f) $(base64 -w0 $f.jpg)"; }
tap() { adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb shell cat /sdcard/u.xml > u.xml; xy=$(python3 - "$1" <<'P'
import re,sys
s=open('u.xml',errors='ignore').read()
for m in re.finditer(r'<node [^>]*>',s):
    n=m.group(0)
    if re.search(r'(text|content-desc)="[^"]*'+sys.argv[1]+'[^"]*"',n,re.I):
        a,b,c,d=map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups()); print((a+c)//2,(b+d)//2); break
P
); echo "tap $1 -> $xy"; [ -n "$xy" ] && adb shell input tap $xy; sleep 3; }
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null; sleep 20; shot start
tap "Wait"; tap "^Got it|^Dismiss|^Close"; shot main
adb shell input tap 71 209; sleep 2; shot drawer
adb shell input swipe 500 1900 500 500 200; sleep 2; shot drawer2
adb shell input swipe 500 1900 500 500 200; sleep 1; adb shell input tap 256 2264; sleep 4; shot settings
adb shell input swipe 500 1900 500 500 200; sleep 1; adb shell input swipe 500 1900 500 500 200; sleep 1; adb shell input swipe 500 1900 500 500 200; sleep 2; shot settings2
adb shell cat /sdcard/u.xml | head -c 200; adb shell uiautomator dump /sdcard/u.xml; adb shell cat /sdcard/u.xml | grep -o 'text="[^"]*"' | sort -u | head -40
for t in "69 mod" Theme; do tap "$t"; shot "p_${t// /}"; adb shell input keyevent 4; sleep 2; done
adb logcat -d | grep -A25 "FATAL EXCEPTION" | head -60 | sed 's/^/CRASH /'
echo done

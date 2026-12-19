#!/bin/sh
set -e
# 1) javac
javac -source 8 -target 8 -classpath android.jar:json.jar -d classes src/iflytek/sn/com/MainActivity.java
# 2) D8
java -cp r8.jar com.android.tools.r8.D8 --lib android.jar --min-api 22 --output dexout \
  classes/iflytek/sn/com/MainActivity\$*.class classes/iflytek/sn/com/MainActivity.class
# 3) resources + manifest
python3 mk_res.py
python3 gen_manifest.py
# 4) zip
python3 - <<'PY'
import zipfile
z=zipfile.ZipFile('app_unsigned.apk','w',zipfile.ZIP_DEFLATED)
for n in ['AndroidManifest.xml','classes.dex','resources.arsc','res/drawable/ic_launcher.png']:
    z.write(n,n)
z.close()
PY
# 5) sign v1+v2+v3
java -cp apksig.jar:. SignApk ks.jks 123456 k app_unsigned.apk app.apk
# 6) install
adb install -r app.apk

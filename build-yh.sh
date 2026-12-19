#!/bin/bash
set -e
TC="$HOME/workspace/android-toolchain"
PROJ="$HOME/workspace/yihuan-assistant"
export JAVA_HOME="$TC/jdk"
export ANDROID_HOME="$TC/sdk"
export GRADLE_USER_HOME="$HOME/workspace/.gradle-home"
export LANG=C.UTF-8
export PATH="$JAVA_HOME/bin:$TC/gradle-8.9/bin:$PATH"
export JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true"
export GRADLE_OPTS="-Xmx3072m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true"
echo "sdk.dir=$ANDROID_HOME" > "$PROJ/local.properties"
mkdir -p "$GRADLE_USER_HOME"

# egress proxy CA rotates when the VM is replaced; re-import it every build
if [ -f /usr/local/share/ca-certificates/hatch-egress-ca.crt ]; then
  "$JAVA_HOME/bin/keytool" -delete -cacerts -storepass changeit -alias hatch-egress-ca >/dev/null 2>&1 || true
  "$JAVA_HOME/bin/keytool" -importcert -cacerts -storepass changeit -noprompt -alias hatch-egress-ca -file /usr/local/share/ca-certificates/hatch-egress-ca.crt >/dev/null 2>&1 || true
fi


# local forwarding proxy (Java cannot talk to the egress proxy directly)
python3 "$TC/fwdproxy.py" 18080 > /tmp/fwdproxy.log 2>&1 &
PROXY_PID=$!
trap 'kill $PROXY_PID 2>/dev/null; rm -f "$GRADLE_USER_HOME/gradle.properties"' EXIT
sleep 1
cat > "$GRADLE_USER_HOME/gradle.properties" <<'EOF'
systemProp.http.proxyHost=127.0.0.1
systemProp.http.proxyPort=18080
systemProp.http.nonProxyHosts=localhost|127.0.0.1
systemProp.https.proxyHost=127.0.0.1
systemProp.https.proxyPort=18080
systemProp.https.nonProxyHosts=localhost|127.0.0.1
EOF

cd "$PROJ"
echo "=== building assembleDebug ==="
gradle --no-daemon --console=plain \
  -Dorg.gradle.jvmargs="-Xmx3072m -XX:MaxMetaspaceSize=768m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true" \
  -Dorg.gradle.workers.max=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  :app:assembleDebug 2>&1 | tail -40
echo "=== outputs ==="
find app/build/outputs -name '*.apk' -exec ls -la {} \; 2>/dev/null || echo "no apk"
echo "BUILD DONE"

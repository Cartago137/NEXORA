#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cd "$work"
git clone --depth 1 --branch 0.10.5 https://github.com/mgba-emu/mgba.git mgba
test "$(git -C mgba rev-parse HEAD)" = 26b7884bc25a5933960f3cdcd98bac1ae14d42e2
# Upstream sets a macOS-only deployment target even when cross-compiling.
sed -i.bak '/set(CMAKE_OSX_DEPLOYMENT_TARGET /d' mgba/CMakeLists.txt
build_core() {
    local dest=$1
    shift
    cmake -S mgba -B "$dest" -DLIBMGBA_ONLY=ON -DCMAKE_POLICY_VERSION_MINIMUM=3.5 -DCMAKE_BUILD_TYPE=Release "$@"
    cmake --build "$dest" --target mgba -j4
}
build_core host
clang -Imgba/include -Ihost/include "$root/ios/Core.c" "$root/ios/Smoke.c" host/libmgba.a -framework Foundation -o smoke
./smoke >smoke.log || { tail -30 smoke.log; exit 1; }
grep 'frames OK' smoke.log
build_core phone -DCMAKE_SYSTEM_NAME=iOS -DCMAKE_OSX_SYSROOT=iphoneos -DCMAKE_OSX_ARCHITECTURES=arm64 -DCMAKE_OSX_DEPLOYMENT_TARGET=17.0
sdk=$(xcrun --sdk iphoneos --show-sdk-path)
xcrun clang -target arm64-apple-ios17.0 -isysroot "$sdk" -O2 -Imgba/include -Iphone/include -c "$root/ios/Core.c" -o Core.o
swift "$root/ios/Icon.swift" "$root/app/src/main/res/drawable/nexora_cat_mascot.xml"

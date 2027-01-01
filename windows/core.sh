set -euo pipefail
git clone --depth 1 -b 0.10.5 https://github.com/mgba-emu/mgba.git upstream
test "$(git -C upstream rev-parse HEAD)" = 26b7884bc25a5933960f3cdcd98bac1ae14d42e2
cmake -G Ninja -S upstream -B core-build -DCMAKE_C_COMPILER=gcc -DCMAKE_CXX_COMPILER=g++ -DLIBMGBA_ONLY=ON -DCMAKE_BUILD_TYPE=Release -DCMAKE_POLICY_VERSION_MINIMUM=3.5
cmake --build core-build --target mgba -j4
mkdir -p dist/Licenses
gcc -O2 -shared -static-libgcc -Iios -Iupstream/include -Icore-build/include ios/Core.c windows/Audio.c core-build/libmgba.a -o dist/NexoraCore.dll -Wl,--export-all-symbols,--out-implib,core-build/nx.a -lws2_32 -lshlwapi -lwinmm -lole32 -luuid -static -s
gcc -O2 ios/Smoke.c core-build/nx.a -o dist/check.exe -static
(cd dist && ./check.exe && rm check.exe)
cp app/src/main/assets/licenses/*.txt dist/Licenses/
objdump -p dist/NexoraCore.dll | grep 'DLL Name'

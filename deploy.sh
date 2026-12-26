#!/bin/bash
set -e
cd /tmp/deploy2
node check.js
if [ -n "$1" ]; then sed -i "s/morshed-v[0-9]*/morshed-v$1/g" sw.js; fi
timeout 115 npx --yes surge . morshed-teacher.surge.sh 2>&1 | tail -2

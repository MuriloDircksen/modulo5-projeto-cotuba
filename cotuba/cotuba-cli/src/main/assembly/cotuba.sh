#!/usr/bin/env sh
#
# Sobe o Cotuba no module-path. Rode de qualquer diretório:
#
#   ./cotuba.sh -d ../meu-livro -f epub -o meu-livro.epub
#
# Para ativar um plugin, largue o jar dele (e os das dependências dele) em plugins/.

set -e

DIR=$(cd "$(dirname "$0")" && pwd)

exec java \
    --module-path "$DIR/modules:$DIR/plugins" \
    -classpath "$DIR/classpath/*" \
    @"$DIR/cotuba.args" \
    "$@"

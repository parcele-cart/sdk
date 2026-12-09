#!/usr/bin/env bash
# Roda a collection pelo terminal, por padrão no SANDBOX da V1.
#
# API (sandbox):
#   ./run.sh --api v1   SANDBOX da V1 (padrão)
#   ./run.sh --api v2   ambiente da V2 (release/v2 no Cloud Run)
#   O resultado fica em newman/<api>.json, para comparar V1 com V2.
#
# Credenciais (em ordem de prioridade):
#   1. argumentos:          ./run.sh --client-id <id> --client-secret <secret>
#   2. variáveis de ambiente: CLIENT_ID=<id> CLIENT_SECRET=<secret> ./run.sh
#   3. arquivo local sandbox.postman_environment.json (fora do git)
#   4. se nada disso existir, pergunta no terminal (o secret não aparece na tela)
#
# Qualquer outra variável da collection (CUSTOMER_*, CARD_*, BASE_URL) também pode
# vir do ambiente do shell. Argumentos que o script não conhece vão direto para o
# newman (ex.: --folder "Autenticação").
set -euo pipefail

cd "$(dirname "$0")"

ENV_FILE="sandbox.postman_environment.json"
[ -f "$ENV_FILE" ] || ENV_FILE="sandbox.postman_environment.example.json"

V1_BASE_URL="https://api-sandbox.parcelecart.com.br"
V2_DEFAULT_BASE_URL="https://saturno-api-release-v2-446535718475.us-central1.run.app"
API="v1"

NEWMAN_ARGS=()
while [ $# -gt 0 ]; do
  case "$1" in
    --client-id) CLIENT_ID="$2"; shift 2 ;;
    --client-secret) CLIENT_SECRET="$2"; shift 2 ;;
    --api) API="$2"; shift 2 ;;
    *) NEWMAN_ARGS+=("$1"); shift ;;
  esac
done

# URL da API escolhida. BASE_URL informado pelo usuário tem prioridade.
case "$API" in
  v1) BASE_URL="${BASE_URL:-$V1_BASE_URL}" ;;
  v2) BASE_URL="${BASE_URL:-${V2_BASE_URL:-$V2_DEFAULT_BASE_URL}}" ;;
  *) echo "--api deve ser v1 ou v2" >&2; exit 1 ;;
esac
export BASE_URL

# Sem credencial no argumento, no ambiente nem no arquivo local: pergunta.
if [ -z "${CLIENT_ID:-}" ] && [ "$ENV_FILE" = "sandbox.postman_environment.example.json" ] && [ -t 0 ]; then
  read -r -p "CLIENT_ID: " CLIENT_ID
fi
if [ -z "${CLIENT_SECRET:-}" ] && [ "$ENV_FILE" = "sandbox.postman_environment.example.json" ] && [ -t 0 ]; then
  read -r -s -p "CLIENT_SECRET: " CLIENT_SECRET
  echo
fi

VARS=(BASE_URL CLIENT_ID CLIENT_SECRET
  CUSTOMER_NAME CUSTOMER_EMAIL CUSTOMER_DOCUMENT CUSTOMER_IP
  CUSTOMER_ADDRESS_STREET CUSTOMER_ADDRESS_NUMBER CUSTOMER_ADDRESS_COMPLEMENT
  CUSTOMER_ADDRESS_NEIGHBORHOOD CUSTOMER_ADDRESS_CITY CUSTOMER_ADDRESS_STATE
  CUSTOMER_ADDRESS_POSTAL_CODE CARD_NUMBER CARD_CVV)

# Junta os valores num arquivo de ambiente temporário (apagado no fim), para o
# secret não aparecer na lista de processos nem no histórico do shell.
TMP_ENV="$(mktemp -t postman-env.XXXXXX)"
trap 'rm -f "$TMP_ENV"' EXIT
export POSTMAN_VARS="${VARS[*]}"
export CLIENT_ID="${CLIENT_ID:-}" CLIENT_SECRET="${CLIENT_SECRET:-}"
node -e '
  const fs = require("fs");
  const [src, dst] = process.argv.slice(1);
  const env = JSON.parse(fs.readFileSync(src, "utf8"));
  for (const name of process.env.POSTMAN_VARS.split(" ")) {
    const value = process.env[name];
    if (!value) continue;
    const item = env.values.find((v) => v.key === name);
    if (item) item.value = value;
    else env.values.push({ key: name, value, type: "default", enabled: true });
  }
  fs.writeFileSync(dst, JSON.stringify(env));
' "$ENV_FILE" "$TMP_ENV"

mkdir -p newman
echo "API: $API ($BASE_URL) · ambiente: $ENV_FILE · resultado: newman/$API.json"
npx --no-install newman run collection.json -e "$TMP_ENV" \
  -r cli,json --reporter-json-export "newman/$API.json" \
  ${NEWMAN_ARGS[@]+"${NEWMAN_ARGS[@]}"}

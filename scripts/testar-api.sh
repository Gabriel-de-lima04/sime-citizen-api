#!/usr/bin/env bash
# Teste ponta a ponta da API (CRUD + códigos HTTP + persistência).
# Uso:  bash scripts/testar-api.sh                                   (local)
#       bash scripts/testar-api.sh https://sime-citizen-api-99659.azurewebsites.net   (Azure)
set -uo pipefail
BASE="${1:-http://localhost:8080}/api/v1"
H="Content-Type: application/json"

req() { # método url [json]
  local out code body
  out=$(curl -s -w $'\n%{http_code}' -X "$1" "$2" -H "$H" ${3:+-d "$3"})
  code=$(tail -n1 <<<"$out"); body=$(sed '$d' <<<"$out")
  echo "[$code] $1 ${2#$BASE}" >&2
  [ -n "$body" ] && echo "$body" | head -c 400 >&2 && echo >&2
  echo "$body"
}
id() { grep -o '"id":[0-9]*' | head -1 | cut -d: -f2; }

R=$(req POST "$BASE/regioes" '{"nome":"Jardim Pantanal '"$RANDOM"'","cidade":"São Paulo","uf":"SP","nivelRisco":"ALTO","populacaoEstimada":45000,"areaKm2":3.75}' | id)
C=$(req POST "$BASE/cidadaos" '{"nome":"Maria Souza","email":"maria'"$RANDOM"'@email.com","telefone":"(11) 98888-7777","regiaoId":'"$R"'}' | id)
E=$(req POST "$BASE/eventos-urbanos" '{"tipo":"ALAGAMENTO","descricao":"Rua alagada, carros ilhados","gravidade":4,"regiaoId":'"$R"',"reportanteId":'"$C"'}' | id)
A=$(req POST "$BASE/alertas-urbanos" '{"titulo":"Alerta de alagamento","mensagem":"Evite a região e procure locais altos.","nivel":"ALERTA","eventoId":'"$E"'}' | id)

req GET "$BASE/regioes" >/dev/null
req GET "$BASE/cidadaos/$C" >/dev/null
req GET "$BASE/eventos-urbanos?status=ABERTO" >/dev/null
req GET "$BASE/alertas-urbanos?ativos=true" >/dev/null
req PUT "$BASE/eventos-urbanos/$E" '{"tipo":"ALAGAMENTO","descricao":"Água baixou, via liberada","gravidade":4,"status":"RESOLVIDO","regiaoId":'"$R"'}' >/dev/null
req GET "$BASE/alertas-urbanos/$A" >/dev/null

echo "--- erros esperados ---" >&2
req POST "$BASE/regioes" '{"nome":"","uf":"SPX"}' >/dev/null          # 400
req GET  "$BASE/regioes/999999" >/dev/null                             # 404
req DELETE "$BASE/regioes/$R" >/dev/null                               # 409 (tem vínculos)

echo "--- exclusões ---" >&2
req DELETE "$BASE/alertas-urbanos/$A" >/dev/null                       # 204
req DELETE "$BASE/eventos-urbanos/$E" >/dev/null                       # 204
req DELETE "$BASE/cidadaos/$C" >/dev/null                              # 204
req DELETE "$BASE/regioes/$R" >/dev/null                               # 204

#!/usr/bin/env bash
# Chay that cac ca thanh cong va loi bien cua Van de 1-3 tren du lieu mau vua nap lai.
# Dieu kien: backend dang chay o cong 8080 voi PAWCARE_TODAY=2026-12-20, vua nap database/init.sql
# (hoac khoi dong voi --spring.profiles.active=reset). Dung: bash scripts/evidence.sh
BASE="${BASE:-http://localhost:8080}"

call() { # call METHOD PATH [JSON]
  local method="$1" path="$2" body="$3"
  if [ -n "$body" ]; then
    echo "> $method $path $body"
    curl -s -w '\n< HTTP %{http_code}\n' -X "$method" -H 'Content-Type: application/json' -d "$body" "$BASE$path"
  else
    echo "> $method $path"
    curl -s -w '\n< HTTP %{http_code}\n' -X "$method" "$BASE$path"
  fi
  echo
}

echo "===== HEALTH ====="
call GET /api/health

echo "===== VAN DE 1: danh sach, loc ====="
call GET /api/stays
call GET "/api/stays?petName=%20milo%20"
call GET "/api/stays?petName=MILO"
call GET "/api/stays?status=CANCELLED"
call GET "/api/stays?petName=o&status=BOOKED"
call GET "/api/stays?status=PENDING"
call GET "/api/stays?status=booked"

echo "===== VAN DE 1: tao don ====="
call POST /api/stays '{"petName":"Tom","ownerName":"Ngo Van Long","kennelType":"LARGE","checkInDate":"2026-12-26","nights":3}'
call POST /api/stays '{"petName":"Mimi","ownerName":"Ly Thu Trang","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1}'
call POST /api/stays '{"petName":"Rex","ownerName":"Phan Duc Tri","kennelType":"LARGE","checkInDate":"2026-12-30","nights":5}'
call POST /api/stays '{"petName":"Coco","ownerName":"Mai Lan","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-02-31","nights":2}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-19","nights":2}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"26-12-2026","nights":2}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":0}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":31}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":1.5}'
call POST /api/stays '{"petName":"   ","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2}'
call POST /api/stays '{"petName":"Bad","ownerName":"X","kennelType":"MEDIUM","checkInDate":"2026-12-24","nights":2}'

echo "===== VAN DE 1: huy don ====="
call POST /api/stays/12/cancel
call POST /api/stays/4/cancel
call POST /api/stays/5/cancel
call POST /api/stays/999/cancel
call GET "/api/stays?status=CANCELLED"

echo "===== VAN DE 2: doi lich ====="
call POST /api/stays/1/reschedule '{"newDate":"2026-12-27"}'
call POST /api/stays/2/reschedule '{"newDate":"2026-12-29"}'
call POST /api/stays/3/reschedule '{"newDate":"2026-12-26"}'
call POST /api/stays/1/reschedule '{"newDate":"2026-12-26"}'
call POST /api/stays/1/reschedule '{"newDate":"2026-12-28"}'
call POST /api/stays/1/reschedule '{"newDate":"2026-12-31"}'
call POST /api/stays/4/reschedule '{"newDate":"2026-12-30"}'
call POST /api/stays/999/reschedule '{"newDate":"2026-12-30"}'
call POST /api/stays/6/reschedule '{"newDate":"2026-02-30"}'
call POST /api/stays/6/reschedule '{"newDate":"2026-12-26"}'
call POST /api/stays/6/reschedule '{"newDate":"2026-12-19"}'
call POST /api/stays/6/reschedule '{}'
call GET /api/stays/1/history

echo "===== VAN DE 3: hoan tat don ====="
call POST /api/stays/2/complete '{"loyaltyCode":"PAW10"}'
call POST /api/stays/11/complete '{"loyaltyCode":"PAW10"}'
call POST /api/stays/6/complete '{"loyaltyCode":"PAW10"}'
call POST /api/stays/7/complete '{"loyaltyCode":"SALE50"}'
call POST /api/stays/7/complete
call POST /api/stays/2/complete
call POST /api/stays/2/cancel
call POST /api/stays/2/reschedule '{"newDate":"2026-12-31"}'
call POST /api/stays/999/complete

echo "===== VAN DE 3: bao cao ngay ====="
call GET "/api/reports/daily?date=2026-12-29"
call GET "/api/reports/daily?date=2026-12-26"
call GET "/api/reports/daily?date=2026-12-30"
call GET /api/reports/daily
call GET "/api/reports/daily?date=2026-13-01"
call GET "/api/reports/daily?date=29/12/2026"

echo "===== DANH SACH CUOI ====="
call GET /api/stays

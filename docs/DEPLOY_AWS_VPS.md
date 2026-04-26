# Deploy AWS/VPS chuyên nghiệp

## 1. Chuẩn bị hạ tầng AWS

1. Tạo 1 EC2 Ubuntu 24.04 LTS.
2. Chọn security group mở `22`, `80`, `443`.
3. Gắn Elastic IP để IP không đổi.
4. Trỏ domain về Elastic IP.

## 2. Cài Docker trên VPS

```bash
sudo apt update && sudo apt upgrade -y
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER
newgrp docker
docker --version
docker compose version
```

## 3. Clone repo lên server

```bash
sudo mkdir -p /opt/department_website
sudo chown -R $USER:$USER /opt/department_website
cd /opt/department_website
git clone https://github.com/HuynhNe26/department_website.git .
```

## 4. Tạo file môi trường production

Tạo `.env` ngay trong `/opt/department_website`:

```bash
POSTGRES_DB=department_rental
POSTGRES_USER=postgres
POSTGRES_PASSWORD=super-strong-password
JWT_ACCESS_SECRET=generate-64-char-secret
JWT_REFRESH_SECRET=generate-64-char-secret
APP_ALLOWED_ORIGINS=https://your-domain.com
CLOUDINARY_URL=cloudinary://<your_api_key>:<your_api_secret>@dimvv9vmf
```

## 5. Chạy production bằng Docker Compose

```bash
cd /opt/department_website
docker compose -f docker-compose.prod.yml up -d
docker compose -f docker-compose.prod.yml ps
docker compose -f docker-compose.prod.yml logs -f backend
```

## 6. Reverse proxy và HTTPS

Triển khai Nginx hoặc Caddy phía trước container web:

### Nginx ví dụ

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://127.0.0.1:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Sau đó cài HTTPS:

```bash
sudo apt install nginx certbot python3-certbot-nginx -y
sudo certbot --nginx -d your-domain.com
```

## 7. GitHub Actions deploy tự động

Trong GitHub repo, thêm secrets:

- `AWS_EC2_HOST`
- `AWS_EC2_USER`
- `AWS_EC2_SSH_KEY`
- `GHCR_PAT`

Flow:

1. Push lên `main`.
2. Workflow `deploy.yml` build 3 image: `backend`, `web`, `rag-agent`.
3. Push image lên GHCR.
4. SSH vào EC2.
5. `docker compose pull && docker compose up -d`.

## 8. Quy trình deploy mobile thực tế

### Android

```bash
cd frontend/mobile
npm install
npx expo login
npx expo install
npx eas build:configure
npx eas build -p android --profile production
```

Sau đó:

- tải `.aab` lên Google Play Console
- tạo `Production release`
- khai báo icon, privacy policy, screenshots, package name

### iOS

Bạn cần macOS hoặc dùng EAS build cloud:

```bash
npx eas build -p ios --profile production
```

Sau đó upload qua App Store Connect.

## 9. Quy trình release Docker chuyên nghiệp

1. Luôn build image theo commit SHA và `latest`.
2. Tách workflow `ci` và `deploy`.
3. Chỉ deploy nhánh `main`.
4. Dùng GHCR hoặc ECR để lưu image.
5. Bật backup volume PostgreSQL định kỳ.
6. Dùng CloudWatch hoặc Uptime Kuma để giám sát.
7. Đặt `JWT_SECURE_COOKIE=true` trên production.
8. Đổi `APP_ALLOWED_ORIGINS` sang domain thật.

## 10. Checklist trước khi go-live

- Domain + HTTPS hoạt động.
- PostgreSQL volume backup ổn định.
- Cloudinary key thật đã điền.
- GHCR login trên server hoạt động.
- Backend `/actuator/health` trả `UP`.
- Web hiển thị đúng trên điện thoại và tablet.
- Expo app trỏ đúng `EXPO_PUBLIC_API_URL`.

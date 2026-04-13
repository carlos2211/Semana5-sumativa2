# ── Etapa 1: Build React ────────────────────────────────────
FROM node:18-alpine AS build
WORKDIR /app

# Copiar package.json primero
COPY package.json ./


RUN npm install --legacy-peer-deps --loglevel=error

# Instalar explícitamente ajv@8 para asegurar la versión correcta
RUN npm install ajv@^8.12.0 --legacy-peer-deps --loglevel=error

COPY public ./public
COPY src ./src

# CI=false: warnings no se tratan como errores en Docker
ENV CI=false
ENV GENERATE_SOURCEMAP=false

RUN npm run build


FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

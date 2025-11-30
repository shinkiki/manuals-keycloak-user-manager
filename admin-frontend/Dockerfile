# syntax=docker/dockerfile:1.7

FROM node:20-alpine AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .

ARG VITE_API_BASE_URL=/api
ARG VITE_KEYCLOAK_URL=http://localhost/auth
ARG VITE_KEYCLOAK_REALM=manuals
ARG VITE_KEYCLOAK_CLIENT_ID=admin-frontend
ARG VITE_SUPER_ROLE=ROLE_SUPER_ADMIN

ENV VITE_API_BASE_URL=$VITE_API_BASE_URL \
    VITE_KEYCLOAK_URL=$VITE_KEYCLOAK_URL \
    VITE_KEYCLOAK_REALM=$VITE_KEYCLOAK_REALM \
    VITE_KEYCLOAK_CLIENT_ID=$VITE_KEYCLOAK_CLIENT_ID \
    VITE_SUPER_ROLE=$VITE_SUPER_ROLE

RUN npm run build

FROM nginx:1.27-alpine
WORKDIR /usr/share/nginx/html

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist .

EXPOSE 4173
CMD ["nginx", "-g", "daemon off;"]

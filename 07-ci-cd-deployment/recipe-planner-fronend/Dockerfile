# Build: React App als statische Dateien bauen
FROM node:20-alpine AS build
WORKDIR /app
COPY package.json ./
RUN npm install --no-audit --no-fund
COPY public ./public
COPY src ./src
# ESLint aus: ohne package-lock installiert npm ein neueres eslint-plugin-jest, das react-scripts 5 nicht kennt
RUN DISABLE_ESLINT_PLUGIN=true npm run build

# Run: nginx liefert die Dateien aus
FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
EXPOSE 80

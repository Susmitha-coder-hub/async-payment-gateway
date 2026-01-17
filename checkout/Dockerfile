# Build stage for Widget
FROM node:20-alpine AS widget-build
WORKDIR /widget
COPY checkout-widget/package*.json ./
RUN npm install
COPY checkout-widget/ ./
RUN npm run build

# Build stage for Checkout App
FROM node:20-alpine AS checkout-build
WORKDIR /app
COPY checkout/package*.json ./
RUN npm install
COPY checkout/ ./
# Copy the built SDK into the public folder so it's served as a static asset
COPY --from=widget-build /widget/dist/checkout.js ./public/
RUN npm run build

# Production stage
FROM node:20-alpine
WORKDIR /app
RUN npm install -g serve
COPY --from=checkout-build /app/dist ./dist
EXPOSE 3001
CMD ["serve", "-s", "dist", "-l", "3001"]

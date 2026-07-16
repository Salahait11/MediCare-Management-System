# =============================================================================
# Clinique Atlas Santé — Angular Frontend
# Multi-stage build: Node 20 Alpine (build) → Nginx Alpine (runtime)
# =============================================================================
# Build:   docker compose build frontend
# Run:     docker compose up frontend
# Manual:  docker build --build-arg NODE_ENV=production -t hms-frontend .
# =============================================================================

# ── Stage 1 : BUILD ──────────────────────────────────────────────────────────
FROM node:20-alpine AS build

# Metadata
LABEL maintainer="HMS DevOps"
LABEL stage="builder"

WORKDIR /app

# --- Install dependencies (cache layer isolated from source changes) ----------
# Copy manifests first so this layer is only rebuilt when deps change
COPY package.json package-lock.json ./

# BuildKit npm cache: avoids re-downloading packages across rebuilds
RUN --mount=type=cache,target=/root/.npm \
    npm ci --prefer-offline --no-audit --no-fund

# --- Copy source code (after npm ci to preserve cache layer) -----------------
COPY . .

# --- Build Angular for production --------------------------------------------
# NODE_OPTIONS caps V8 old-space to reduce RAM usage (avoids OOM on CI / Docker Desktop)
# BuildKit Angular cache: speeds up incremental rebuilds significantly
ENV NODE_OPTIONS="--max-old-space-size=2048" \
    NG_CLI_ANALYTICS=false

RUN --mount=type=cache,target=/app/.angular/cache \
    npm run build -- --configuration=production

# ── Stage 2 : RUNTIME (nginx) ────────────────────────────────────────────────
FROM nginx:1.27-alpine AS runtime

LABEL maintainer="HMS DevOps"
LABEL description="Clinique Atlas Santé — Angular SPA served by Nginx"

# Remove default nginx config (we ship our own)
RUN rm -f /etc/nginx/conf.d/default.conf

# ---- Security: create a dedicated non-root user for nginx workers ----------
# nginx master still runs as root (required to bind port 80), but
# worker processes will run as 'nginx' (uid 101) — already exists in nginx:alpine.
# We only need to fix ownership of runtime directories.
RUN chown -R nginx:nginx \
        /var/cache/nginx \
        /var/log/nginx \
        /etc/nginx/conf.d && \
    # nginx.pid is owned by root (master); workers write to /var/cache — already ok
    touch /var/run/nginx.pid && \
    chown nginx:nginx /var/run/nginx.pid

# ---- Copy production-ready nginx config ------------------------------------
COPY nginx.conf /etc/nginx/conf.d/default.conf

# ---- Copy built Angular app from Stage 1 -----------------------------------
# Output path matches angular.json > outputPath: "dist/angular-project"
# Angular 18 builder puts browser assets in dist/angular-project/browser
COPY --from=build /app/dist/angular-project/browser /usr/share/nginx/html

# Fix ownership of web root
RUN chown -R nginx:nginx /usr/share/nginx/html

# ---- Runtime user ----------------------------------------------------------
# Workers run as nginx (non-root). Master still needs root to bind port 80.
# If you use a port > 1024 you could fully drop root; 80 requires it on Linux.
USER nginx

# ---- Expose ----------------------------------------------------------------
EXPOSE 80

# ---- Healthcheck -----------------------------------------------------------
# wget is included in nginx:alpine; check index.html to validate SPA serving
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
  CMD wget -qO- http://127.0.0.1/ > /dev/null 2>&1 || exit 1

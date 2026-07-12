export const environment = {
  production: false,
  /**
   * Empty base = same origin via Angular proxy (proxy.conf.json → :8080).
   * Required for HttpOnly cookie auth (SameSite=Lax).
   * Start with: ng serve --proxy-config proxy.conf.json
   */
  apiBaseUrl: '',
};

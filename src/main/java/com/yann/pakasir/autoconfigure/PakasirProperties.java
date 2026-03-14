package com.yann.pakasir.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the Pakasir SDK.
 *
 * <pre>{@code
 * pakasir:
 *   api-key: your-api-key
 *   project: your-project-slug
 *   sandbox: false
 *   webhook-path: /pakasir/webhook
 * }</pre>
 */
@ConfigurationProperties(prefix = "pakasir")
public class PakasirProperties {

    /** Your Pakasir API key (from project detail page). */
    private String apiKey;

    /** Your project slug. */
    private String project;

    /** Pakasir API base URL. */
    private String baseUrl = "https://app.pakasir.com/api";

    /** Webhook endpoint path (default: /pakasir/webhook). */
    private String webhookPath = "/pakasir/webhook";

    /** Enable sandbox/simulation mode. */
    private boolean sandbox = false;

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getProject() { return project; }
    public void setProject(String project) { this.project = project; }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getWebhookPath() { return webhookPath; }
    public void setWebhookPath(String webhookPath) { this.webhookPath = webhookPath; }

    public boolean isSandbox() { return sandbox; }
    public void setSandbox(boolean sandbox) { this.sandbox = sandbox; }
}

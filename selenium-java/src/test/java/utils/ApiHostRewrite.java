package utils;

import org.openqa.selenium.chrome.ChromeDriver;

import java.util.HashMap;
import java.util.Map;

/**
 * The deployed frontend bundle sends API and audio requests to
 * https://tunestream-backend.onrender.com, which does not serve this API.
 * Browser tests rewrite those requests to BACKEND_URL so checks reach the
 * configured deployment. The original application is not modified.
 */
public final class ApiHostRewrite {
    private ApiHostRewrite() {
    }

    public static void install(ChromeDriver driver) {
        String target = TestConfig.backendUrl().replace("\\", "\\\\").replace("\"", "\\\"");
        String source = """
            (() => {
              const fromHost = "https://tunestream-backend.onrender.com";
              const toHost = "%s";
              const rewrite = (url) => (typeof url === "string" ? url.split(fromHost).join(toHost) : url);
              const originalOpen = XMLHttpRequest.prototype.open;
              XMLHttpRequest.prototype.open = function(method, url, ...rest) {
                return originalOpen.call(this, method, rewrite(url), ...rest);
              };
              const originalFetch = window.fetch;
              window.fetch = function(input, init) {
                if (typeof input === "string") {
                  input = rewrite(input);
                } else if (input && typeof input.url === "string") {
                  input = new Request(rewrite(input.url), input);
                }
                return originalFetch.call(this, input, init);
              };
              const descriptor = Object.getOwnPropertyDescriptor(HTMLMediaElement.prototype, "src");
              if (descriptor && descriptor.set) {
                Object.defineProperty(HTMLMediaElement.prototype, "src", {
                  configurable: true,
                  enumerable: descriptor.enumerable,
                  get: descriptor.get,
                  set(value) {
                    descriptor.set.call(this, rewrite(String(value)));
                  },
                });
              }
            })();
            """.formatted(target);

        Map<String, Object> params = new HashMap<>();
        params.put("source", source);
        driver.executeCdpCommand("Page.addScriptToEvaluateOnNewDocument", params);
    }
}

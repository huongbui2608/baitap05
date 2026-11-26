package vn.iotstar.config;

import org.apache.catalina.*;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.net.URI;
import java.net.URL;

public class JSPStaticResourceConfigurer implements LifecycleListener {

    private final Context context;

    public JSPStaticResourceConfigurer(Context context) {
        this.context = context;
    }

    private final String subPath = "/META-INF";

    @Override
    public void lifecycleEvent(LifecycleEvent event) {
        if (!event.getType().equals(Lifecycle.CONFIGURE_START_EVENT)) {
            return;
        }

        try {
            final URL finalLocation = getUrl();
            if (finalLocation != null) {
                this.context.getResources().createWebResourceSet(
                        WebResourceRoot.ResourceSetType.RESOURCE_JAR,
                        "/",
                        finalLocation,
                        subPath
                );
            }
        } catch (Throwable t) {
            System.err.println("Notice: JSPStaticResourceConfigurer skipped resource set creation: " + t.getMessage());
        }
    }

    private URL getUrl() {
        try {
            final URL location = this.getClass().getProtectionDomain().getCodeSource().getLocation();
            if (location == null) return null;

            if (ResourceUtils.isFileURL(location)) {
                return location;
            }

            String path = location.getPath();
            // Xử lý nested URL trong Spring Boot 3
            path = path.replaceFirst("^nested:", "").replaceFirst("^jar:nested:", "");

            if (path.contains(".war!")) {
                path = path.substring(0, path.indexOf(".war!") + 4);
                return new File(path).toURI().toURL();
            } else if (path.contains(".jar!")) {
                path = path.substring(0, path.indexOf(".jar!") + 4);
                return new File(path).toURI().toURL();
            } else if (path.contains("!")) {
                path = path.substring(0, path.indexOf("!"));
                return new File(path).toURI().toURL();
            }

            return new URI("jar:file", path + "!/", null).toURL();
        } catch (Exception e) {
            System.err.println("Warning resolving location URL: " + e.getMessage());
            return null;
        }
    }
}

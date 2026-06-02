package net.sf.log4jdbc.properties;

import net.sf.log4jdbc.TestAncestor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassLoaderTest extends TestAncestor {
    private final static Logger log = LogManager.getLogger(LoadPropertiesFromFileTest.class.getName());

    /**
     * Default constructor.
     */
    public ClassLoaderTest() {
        super();
    }

    @Override
    protected Logger getLogger() {
        return log;
    }

    /**
     * Try to load the properties from a properties file.
     */
    @Test
    public void classloaderListup() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // 상위 클래스로더를 추적하며 모든 URL을 수집
        List<URL> urls = new ArrayList<>();
        ClassLoader currentCl = cl;
        while (currentCl != null) {
            if (currentCl instanceof URLClassLoader) {
                for (URL url : ((URLClassLoader) currentCl).getURLs()) {
                    urls.add(url);
                }
            }
            currentCl = currentCl.getParent();
        }

        // 수집된 경로에서 파일 검색
        for (URL url : urls) {
            try {
                File file = new File(url.toURI());
                if (file.isDirectory()) {
                    // 1. 일반 디렉터리(src/main/resources 등) 내부 탐색
                    findResourcesInDir(file, file.getAbsolutePath());
                } else if (file.isFile() && file.getName().endsWith(".jar")) {
                    // 2. 패키징된 JAR 파일 내부 탐색
                    //findResourcesInJar(file);
                }
            } catch (Exception e) {
                // 특정 URL 변환 실패 시 무시하고 진행
            }
        }
    }

    // 디렉터리용 재귀 탐색 함수
    private static void findResourcesInDir(File dir, String rootPath) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                findResourcesInDir(file, rootPath);
            } else {
                // 루트 경로를 제외한 상대 경로 계산 (cl.getResourceAsStream에 넣을 문자열)
                String relativePath = file.getAbsolutePath()
                        .substring(rootPath.length() + 1)
                        .replace("\\", "/");
                System.out.println(relativePath);
            }
        }
    }

    // JAR 파일용 탐색 함수
    private static void findResourcesInJar(File jarFile) throws IOException {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                // 디렉터리가 아니고, META-INF 같은 메타데이터가 아닌 일반 리소스만 필터링
                if (!entry.isDirectory() && !entry.getName().startsWith("META-INF")) {
                    System.out.println(entry.getName());
                }
            }
        }
    }
}

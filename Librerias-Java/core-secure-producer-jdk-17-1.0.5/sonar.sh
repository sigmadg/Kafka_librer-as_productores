mvn clean package

E:/Sonar/sonar-scanner/bin/sonar-scanner.bat \
-Dsonar.projectName=library-core-secure-producer \
-Dsonar.projectKey=library-core-secure-producer \
-Dsonar.sources=. \
-Dsonar.java.binaries=. \
-Dsonar.exclusions=**/*.xml,**/*.html,**/*.jsp,**/*Test.java,src/test/**,**/*Tests.java \
-Dsonar.javascript.lcov.reportPaths=/target/site/jacoco/jacoco.xml \
-Dsonar.coverage.exclusions=src/**/constant/**,src/test/** \
-Dsonar.sourceEncoding=UTF-8 \
-Dsonar.host.url=http://10.57.113.51:9000/ \
-Dsonar.login=6f0fc7357ab6142128e3ae3519eb81cfddb217cb

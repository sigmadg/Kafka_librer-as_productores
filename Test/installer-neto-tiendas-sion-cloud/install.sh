jars=(library-producer-neto-tiendas-sion-cloud-1.0.0)
for t in ${jars[@]}; do
  echo $t
  mvn install:install-file -Dfile=$t.jar -DpomFile=$t.pom
done

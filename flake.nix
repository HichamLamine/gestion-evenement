{
  description = "JEE event management: JDK + Maven + Tomcat + jdtls";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs = {nixpkgs, ...}: let
    system = "x86_64-linux";
    pkgs = nixpkgs.legacyPackages.${system};
    jdk = pkgs.jdk21;
    tomcat = pkgs.tomcat10;

    app-sync = pkgs.writeShellApplication {
      name = "app-sync";
      runtimeInputs = [jdk pkgs.maven pkgs.rsync];
      text = ''
        cd "$PRJ_ROOT"
        trap 'echo "✘ build failed, still serving the previous version" >&2' ERR
        t=$(date +%s%N)
        web=target/gestion-evenements
        mkdir -p target

        if [ pom.xml -nt target/.pom-stamp ]; then
          mvn -o -q -Dmaven.test.skip=true compile war:exploded
          touch target/.pom-stamp
        fi

        rm -rf target/cls
        cp -r src/main/resources target/cls
        find src/main/java -name '*.java' > target/sources.txt
        javac -nowarn -proc:none --release 17 \
          -cp "$CATALINA_HOME/lib/*:$web/WEB-INF/lib/*" \
          -d target/cls @target/sources.txt

        rsync -ac --delete target/cls/ "$web/WEB-INF/classes/"
        rsync -a src/main/webapp/ "$web/"
        ms=$(( ($(date +%s%N) - t) / 1000000 ))
        printf '✔ ok (%d.%ds)\n' $((ms / 1000)) $((ms % 1000 / 100))
      '';
    };

    # Tomcat serves, watchexec re-syncs on every save.
    app-dev = pkgs.writeShellApplication {
      name = "app-dev";
      runtimeInputs = [app-sync pkgs.watchexec];
      text = ''
        app-sync

        rm -rf "$CATALINA_BASE/conf" "$CATALINA_BASE/webapps"
        mkdir -p "$CATALINA_BASE"/{logs,temp,work,webapps}
        cp -r --no-preserve=mode "$CATALINA_HOME/conf" "$CATALINA_BASE/conf"
        sed -i 's|<Engine name="Catalina"|<Engine backgroundProcessorDelay="1" name="Catalina"|' \
          "$CATALINA_BASE/conf/server.xml"
        mkdir -p "$CATALINA_BASE/conf/Catalina/localhost"
        echo "<Context docBase=\"$PRJ_ROOT/target/gestion-evenements\" reloadable=\"true\"/>" \
          > "$CATALINA_BASE/conf/Catalina/localhost/ROOT.xml"

        export CATALINA_OPTS="-XX:TieredStopAtLevel=1 -XX:+UseSerialGC"
        "$CATALINA_HOME/bin/catalina.sh" run &
        pid=$!
        trap 'kill "$pid" 2>/dev/null || true' EXIT

        cd "$PRJ_ROOT"
        watchexec --postpone --watch src --watch pom.xml \
          --debounce 200ms --on-busy-update queue -- app-sync
      '';
    };
  in {
    devShells.${system}.default = pkgs.mkShell {
      packages = [jdk pkgs.maven tomcat pkgs.jdt-language-server app-sync app-dev];

      JAVA_HOME = "${jdk.home}";
      CATALINA_HOME = "${tomcat}";

      shellHook = ''
        export PRJ_ROOT="$(git rev-parse --show-toplevel 2>/dev/null || pwd)"
        export CATALINA_BASE="$PRJ_ROOT/.tomcat"
        echo "app-dev: build + Tomcat on :8080 with live sync (jdtls for the editor)"
      '';
    };
  };
}

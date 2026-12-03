{
  pkgs,
  lib,
  config,
  ...
}: {
  # devenv.sh/languages/
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk25;
    gradle = {
      enable = true;
      package = pkgs.gradle_9.override {java = pkgs.jdk25;};
    };
  };

  # See full reference at https://devenv.sh/reference/options/
}

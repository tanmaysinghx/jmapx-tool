class Jmapx < Formula
  desc "Java Application Analysis & Mapping Tool"
  homepage "https://github.com/jmapx-tool/jmapx-tool"
  url "https://github.com/jmapx-tool/jmapx-tool/releases/download/v0.1.0/jmapx-macos-arm64.tar.gz"
  sha256 "cf97911cfc9fa0e986313b2f3897e3c5ade3269edaa3ade2cf2d9da74217d2c0"
  license "Apache-2.0"

  def install
    libexec.install Dir["*"]
    bin.install_symlink libexec/"bin/jmapx"
  end

  test do
    system "#{bin}/jmapx", "--version"
  end
end

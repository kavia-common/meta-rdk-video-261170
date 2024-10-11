SUMMARY = "Evergreen Cobalt Core library."
HOMEPAGE = "https://cobalt.dev"

LICENSE = "BSD-3-Clause"
# See https://github.com/youtube/cobalt/blob/master/LICENSE for governing license.
# This license has been stored locally as COBALT_LICENSE
LIC_FILES_CHKSUM = "file://../COBALT_LICENSE;md5=0fca02217a5d49a14dfe2d11837bb34d"

inherit features_check
REQUIRED_DISTRO_FEATURES = "cobalt-25"

FILESEXTRAPATHS_prepend := "${THISDIR}/evergreen:"
DEPENDS += "unzip-native breakpad-native"
OVERRIDES_append = ":${TARGET_FPU}:${@bb.utils.filter('DISTRO_FEATURES', 'cobalt-qa', d)}"

CRX_FILE:arm:hard = "cobalt_evergreen_5.1.2_arm-hardfp_sbversion-16_release_compressed_20240629001855.crx"
DBG_FILE:arm:hard = "libcobalt_5.1.2_unstripped_arm-hardfp_sbversion-16_release_329277ae5edee434.tar.gz"
CRX_FILE_SHA256SUM:arm:hard = "337f93998100f24844fd399ae8c00f8946386dcb6a93db753b0dfd21525611fa"
DBG_FILE_SHA256SUM:arm:hard = "b2a34841b298748177a8a15f098869ccd6d3fa7a99b0d23f3dd7abe6d7f2bacd"

CRX_FILE:arm:hard:cobalt-qa = "cobalt_evergreen_5.1.2_arm-hardfp_sbversion-16_qa_compressed_20240629001855.crx"
DBG_FILE:arm:hard:cobalt-qa = "libcobalt_5.1.2_unstripped_arm-hardfp_sbversion-16_qa_6c887f298242e170.tar.gz"
CRX_FILE_SHA256SUM:arm:hard:cobalt-qa = "10c6b8b0c52d5f99048dd37ebe8f1de3468947740f8706cc264ff40c10f59e61"
DBG_FILE_SHA256SUM:arm:hard:cobalt-qa = "10c09d89f9d7ced0a6277a5233f5a4d1c297bca3bd08b5637a9f648812bf26a6"

CRX_FILE:aarch64 = "cobalt_evergreen_5.1.2_arm64_sbversion-16_release_compressed_20240629001855.crx"
DBG_FILE:aarch64 = "libcobalt_5.1.2_unstripped_arm64_sbversion-16_release_39c4fe8a5eb0f940.tar.gz"
CRX_FILE_SHA256SUM:aarch64 = "e8da1357f6b0ea830ce6e487751f8bfb1bdeff6bcd5f43bb373c192f5634ea33"
DBG_FILE_SHA256SUM:aarch64 = "d0763cbaaec48d415e4c6be07911518c0b78b6d375bafd80e19abe016597691d"

CRX_FILE:aarch64:cobalt-qa = "cobalt_evergreen_5.1.2_arm64_sbversion-16_qa_compressed_20240629001855.crx"
DBG_FILE:aarch64:cobalt-qa = "libcobalt_5.1.2_unstripped_arm64_sbversion-16_qa_3a7aa4a71ab7b308.tar.gz"
CRX_FILE_SHA256SUM:aarch64:cobalt-qa = "9ac69653a4be124c95f3f2dc98b7659f25df4ec0fcc61083643b12981082c6d4"
DBG_FILE_SHA256SUM:aarch64:cobalt-qa = "49e5ba69f5feb78b4ed7cdfb380b176127ed7140a1f0d7de474c517c22f4e111"

PV = "5.1.2"
YT_BASE_URI = "https://github.com/youtube/cobalt/releases/download/25.lts.1"

SRC_URI  = "${YT_BASE_URI}/${CRX_FILE};name=cobalt"
SRC_URI += "${YT_BASE_URI}/${DBG_FILE};name=cobalt_debug;subdir=debug_syms"
SRC_URI += "file://COBALT_LICENSE"
SRC_URI[cobalt.sha256sum] = "${CRX_FILE_SHA256SUM}"
SRC_URI[cobalt_debug.sha256sum] = "${DBG_FILE_SHA256SUM}"

PACKAGECONFIG ?= "use_system_certs"
PACKAGECONFIG[use_system_certs] = ""

inherit breakpad-wrapper
BREAKPAD_BIN = "libcobalt.so"

COBALT_APP_DIR = "/content/data/app/cobalt"

do_patch[noexec] = "1"
do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_preunpack_cleanup() {
    bbnote "cleanup debug syms"
    rm -rf ${WORKDIR}/debug_syms
}
addtask preunpack_cleanup after do_fetch before do_unpack

do_install() {
    install -d "${D}${datadir}${COBALT_APP_DIR}"

    err_code=0

    set +e
    unzip -q -o -d "${D}${datadir}${COBALT_APP_DIR}" "${WORKDIR}/${CRX_FILE}" || err_code=$?
    set -e

    case $err_code in
     0) bbnote "All good";;
     1) bbwarn "Ignore unzip warnings";;
     *) bbfatal "Unzip failed, exit code: $err_code"
    esac

    if ${@bb.utils.contains('PACKAGECONFIG', 'use_system_certs', 'true', 'false', d)}; then
      # use system provided certs
      rm -rf ${D}${datadir}${COBALT_APP_DIR}/content/ssl/certs
      mkdir -p ${D}${datadir}${COBALT_APP_DIR}/content/ssl/
      ln -s /etc/ssl/certs ${D}${datadir}${COBALT_APP_DIR}/content/ssl/certs
    fi

    # intentionally install unstripped libcobalt.so, so symbol generation step will make use of debug libcobalt.so
    install -d "${D}${datadir}${COBALT_APP_DIR}/lib/"
    install -m 0755 ${WORKDIR}/debug_syms/libcobalt.so ${D}${datadir}${COBALT_APP_DIR}/lib/
}

FILES_${PN}  = "${datadir}${COBALT_APP_DIR}/content/*"
FILES_${PN} += "${datadir}${COBALT_APP_DIR}/manifest.json"
FILES_${PN} += "${datadir}${COBALT_APP_DIR}/lib/libcobalt.lz4"
FILES_${PN}-dbg += "${datadir}${COBALT_APP_DIR}/lib/libcobalt.so"
FILES_SOLIBSDEV = ""

INSANE_SKIP_${PN} += "dev-so "
INSANE_SKIP_${PN}-dbg += "dev-so "

PROVIDES = "virtual/cobalt-evergreen"
RPROVIDES_${PN} = "virtual/cobalt-evergreen"

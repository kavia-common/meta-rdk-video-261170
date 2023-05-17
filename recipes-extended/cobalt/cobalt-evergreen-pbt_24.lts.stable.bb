SUMMARY = "Evergreen Cobalt Core library."
HOMEPAGE = "https://cobalt.dev"

LICENSE = "BSD-3-Clause"
# See https://github.com/youtube/cobalt/blob/master/LICENSE for governing license.
# This license has been stored locally as COBALT_LICENSE
LIC_FILES_CHKSUM = "file://../COBALT_LICENSE;md5=0fca02217a5d49a14dfe2d11837bb34d"

inherit features_check
CONFLICT_DISTRO_FEATURES = "cobalt-23"

FILESEXTRAPATHS_prepend := "${THISDIR}/evergreen:"
DEPENDS += "unzip-native breakpad-native"
OVERRIDES_append = ":${TARGET_FPU}"

CRX_FILE_arm_hard = "cobalt_evergreen_4.20.2_arm-hardfp_sbversion-15_release_20231110024234.crx"
DBG_FILE_arm_hard = "libcobalt_4.20.2_unstripped_arm-hardfp_sbversion-15_release_babfdc3f29327b70.tar.gz"
CRX_FILE_SHA256SUM_arm_hard = "7a891d0bbfb26b04bc6a8e7096c79a4428dcc3bf2aa18b8052f14dfd660f538c"
DBG_FILE_SHA256SUM_arm_hard = "cf2913d5466a1fa6b587f91cad845d911ae7bfe2fafce99676f6c1863d395f52"

CRX_FILE_aarch64 = "cobalt_evergreen_4.20.2_arm64_sbversion-15_release_20231110024234.crx"
DBG_FILE_aarch64 = "libcobalt_4.20.2_unstripped_arm64_sbversion-15_release_150377d7d25e45ef.tar.gz"
CRX_FILE_SHA256SUM_aarch64 = "1e0d42c4d399a6fdb2babc36dcb38f2af9d91ab0d13a13684504322060aa3d2f"
DBG_FILE_SHA256SUM_aarch64 = "c65b64d0b953c3949117dcfc06f0602e30a23f8dbe62d005cdcae7c8752165a2"

PV = "4.20.2"
YT_BASE_URI = "https://github.com/youtube/cobalt/releases/download/24.lts.20"
SRC_URI  = "${YT_BASE_URI}/${CRX_FILE};name=cobalt"
SRC_URI += "${YT_BASE_URI}/${DBG_FILE};name=cobalt_debug;subdir=debug_syms"
SRC_URI += "file://COBALT_LICENSE"
SRC_URI[cobalt.sha256sum] = "${CRX_FILE_SHA256SUM}"
SRC_URI[cobalt_debug.sha256sum] = "${DBG_FILE_SHA256SUM}"

PACKAGECONFIG ?= "use_system_certs"
PACKAGECONFIG[use_system_certs] = ""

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
FILES_${PN} += "${datadir}${COBALT_APP_DIR}/lib/libcobalt.so"
FILES_SOLIBSDEV = ""

INSANE_SKIP_${PN} += "dev-so "
INSANE_SKIP_${PN}-dbg += "dev-so "

PROVIDES = "virtual/cobalt-evergreen"
RPROVIDES_${PN} = "virtual/cobalt-evergreen"

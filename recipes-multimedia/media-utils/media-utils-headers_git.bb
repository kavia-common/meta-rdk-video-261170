SUMMARY = "Media Utils Header definitions"
SECTION = "console/utils"

LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b1e01b26bacfc2232046c90a330332b3"

PV = "${RDK_RELEASE}+gitr${SRCPV}"

SRCREV_FORMAT = "rmfaudioheader"
SRC_URI = "git://github.com/rdkcentral/rdk-halif-rmf_audio_capture.git;protocol=https;branch=main;name=rmfaudioheader"
SRCREV_rmfaudioheader = "ba963275db7111b78172480fb5142bd04a544026"

S = "${WORKDIR}/git"

# this is a Header package only, nothing to build
do_compile[noexec] = "1"
do_configure[noexec] = "1"

# also get rid of the default dependency added in bitbake.conf
# since there is no 'main' package generated (empty)
RDEPENDS_${PN}-dev = ""

DEPENDS = "rmfosal"

do_install() {
    install -d ${D}${includedir}/media-utils
    install -d ${D}${includedir}/media-utils/audioCapture
    install -m 0644 ${S}/include/*.h ${D}${includedir}/media-utils/audioCapture
}

do_install[vardepsexclude] += "S"



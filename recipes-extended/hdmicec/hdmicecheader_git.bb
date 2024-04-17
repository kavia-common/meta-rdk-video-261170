SUMMARY = "This recipe compiles and installs hdmicec component."
SECTION = "console/utils"

LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=175792518e4ac015ab6696d16c4f607e"

PV = "${RDK_RELEASE}+git${SRCPV}"

S = "${WORKDIR}/git"

SRC_URI = "${CMF_GIT_ROOT}/rdk/components/generic/hdmicec;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};name=hdmiceclocalheader"
SRCREV_hdmiceclocalheader = "${AUTOREV}"
SRCREV_FORMAT = "hdmicecheader"

SRC_URI_append = " \
     git://github.com/rdkcentral/rdk-halif-hdmi_cec.git;protocol=https;branch=main;destsuffix=git/hdmicecheader;name=hdmicecheader \
"
SRCREV_hdmicecheader = "77ee8c1053f0b253cacd19343f439204775a69e7"

#inherit autotools
#ALLOW_EMPTY_${PN} = "1"

# this is a HAL package only, nothing to build
do_compile[noexec] = "1"
do_configure[noexec] = "1"


do_install(){
    install -d ${D}${includedir}/ccec/drivers
    install -m 0644 ${S}/hdmicecheader/include/*.h ${D}${includedir}/ccec/drivers
    install -m 0644 ${S}/ccec/drivers/include/ccec/drivers/iarmbus/*.h ${D}${includedir}/ccec/drivers
}
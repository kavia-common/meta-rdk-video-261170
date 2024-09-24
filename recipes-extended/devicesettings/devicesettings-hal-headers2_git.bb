SUMMARY = "Devicesettings HAL definition"
SECTION = "console/utils"

LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=175792518e4ac015ab6696d16c4f607e"

PR = "r1"
PV = "3.0+git${SRCPV}"

S = "${WORKDIR}/git/"

SRC_URI = "git://github.com/rdkcentral/rdk-halif-device_settings.git;protocol=git;branch=support/release_2_0_0;tag=2.1.0"
#SRCREV="489ce891c1cf69bfc3d42b90c3e6c2712f1c906b"

# this is a HAL package only, nothing to build
do_compile[noexec] = "1"
do_configure[noexec] = "1"

# also get rid of the default dependency added in bitbake.conf
# since there is no 'main' package generated (empty)
RDEPENDS_${PN}-dev = ""
# to include the headers in the SDK
ALLOW_EMPTY_${PN} = "1"


do_install() {
    install -d ${D}${includedir}/rdk/ds-hal
    install -m 0644 ${S}/include/*.h ${D}${includedir}/rdk/ds-hal
}

do_install[vardepsexclude] += "S"

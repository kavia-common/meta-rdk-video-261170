DESCRIPTION = "Control Manager xraudio hal component"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=2a944942e1496af1886903d274dedb13"

SECTION = "base"
DEPENDS = "xr-voice-sdk-headers ctrlm-xraudio-hal-headers"

SRC_URI  = "${CMF_GIT_ROOT}/rdk/components/generic/xraudio-hal_ctrlm;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH}"
SRCREV = "${AUTOREV}"

S = "${WORKDIR}/git"

INHERIT_BREAKPAD_WRAPPER := "${@bb.utils.contains('BBLAYERS', '${RDKROOT}/meta-rdk', 'breakpad-wrapper', '',d)}"

inherit coverity autotools ${INHERIT_BREAKPAD_WRAPPER}

CFLAGS_append = " -fPIC -D_REENTRANT -D_POSIX_C_SOURCE=200809L -Wall -Werror -rdynamic -DXLOG_MODULE_ID=XLOG_MODULE_ID_XRAUDIO"

XRAUDIO_HAL_CONFIG_MIC     = "${PKG_CONFIG_SYSROOT_DIR}/usr/include/xraudio_hal_config_mic.json"
XRAUDIO_HAL_CONFIG_OEM_ADD = "${S}/../xraudio_hal_config_oem.add.json"
XRAUDIO_HAL_CONFIG_OEM_SUB = "${S}/../xraudio_hal_config_oem.sub.json"

EXTRA_OECONF_append = " CTRLM_XRAUDIO_HAL_CONFIG_MIC=${XRAUDIO_HAL_CONFIG_MIC}"
EXTRA_OECONF_append = " CTRLM_XRAUDIO_HAL_CONFIG_JSON_SUB=${XRAUDIO_HAL_CONFIG_OEM_SUB}"
EXTRA_OECONF_append = " CTRLM_XRAUDIO_HAL_CONFIG_JSON_ADD=${XRAUDIO_HAL_CONFIG_OEM_ADD}"

EXTRA_OECONF_append = " GIT_BRANCH=${CMF_GIT_BRANCH}"

EXTRA_OECONF_append = " VSDK_UTILS_JSON_TO_HEADER=${RECIPE_SYSROOT}/usr/include/vsdk_json_to_header.py VSDK_UTILS_JSON_COMBINE=${RECIPE_SYSROOT}/usr/include/vsdk_json_combine.py"

addtask clean_oem_config after do_unpack before do_configure

do_clean_oem_config() { 
    rm -f ${XRAUDIO_HAL_CONFIG_OEM_ADD} ${XRAUDIO_HAL_CONFIG_OEM_SUB}
}

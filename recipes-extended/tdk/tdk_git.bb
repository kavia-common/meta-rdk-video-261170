SUMMARY = "Test Development Kit for RDK stack"
SECTION = "console/utils"

LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=83580188a48f5ab2614d0345f0833ce3"
FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

PV = "${RDK_RELEASE}+git${SRCPV}"
SRC_URI = "${CMF_GIT_ROOT}/rdkv/tools/tdkv;protocol=${CMF_GIT_PROTOCOL};branch=${CMF_GIT_BRANCH};name=default"
SRC_URI_append = " file://TDK.env "
SRCREV_default = "${AUTOREV}"
SRCREV_FORMAT = "default"

S = "${WORKDIR}/git"

require recipes-extended/tdk/tdk.inc

#Adding new package "tdk-dl" which will be downloaded as RDM package
TDK_DL_PACK:= "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_rdm', '${PN}-dl', '', d)}"
PACKAGE_BEFORE_PN += "${TDK_DL_PACK}"

EXTRA_OECONF_append = "${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk',' --enable-fireboltcompliance', '', d)}"
EXTRA_OECONF_append = " --enable-xupnp"
EXTRA_OECONF_append = " --enable-westeroshal"
EXTRA_OECONF_append = " --enable-storagemanager"
EXTRA_OECONF_append = " --enable-mediautils"

EXTRA_OECONF_append = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone',' --disable-defaultComponents', ' --enable-defaultComponents', d)}"

DEPENDS = "${@bb.utils.contains('DISTRO_FEATURES', 'gstreamer1', ' gstreamer1.0 gstreamer1.0-plugins-base ', 'gstreamer', d)}"

#Standalone compilation of TDK with tdk_standalone distro
DEPENDS_append = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone',' tdk-libraries ', ' ', d)}"

#Waymetric compilation
DEPENDS_append = "${@bb.utils.contains('DISTRO_FEATURES', ' tdk_standalone enable_firebolt_compliance_tdk ',' waymetric ', ' ', d)}"

#Compilation of TDK without tdk_standalone distro
DEPENDS_append = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone', '', ' iarmbus devicesettings rdk-logger iarmmgrs westeros aamp storagemanager virtual/media-utils ', d)}"
DEPENDS_append_client = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone', '', ' netsrvmgr ', d)}"
DEPENDS_append_hybrid = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone', '', ' xupnp virtual/dtcpmgr ', d)}"

DEPENDS_append = " jansson "
DEPENDS_append = " libxml2  jsoncpp jsonrpc libtinyxml2"
RDEPENDS_${PN}_append = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone' , ' tdk-libraries bash ' , ' jsoncpp jsonrpc bash devicesettings ', d)}"

EXTRA_OECONF_append = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone' , ' --enable-tdkgraphics ', ' --disable-tdkgraphics ', d)}"

# This variable used as the condition for compiling TDK components
# for hybrid and client devices
EXTRA_OECONF_append_hybrid = " --enable-hybrid"
EXTRA_OECONF_append_client = " --enable-client"
EXTRA_OECONF_append_qemux86mc = " --enable-qemux86mc"
EXTRA_OECONF_append_qemux86hyb = " --enable-qemux86hyb"
ASNEEDED= ""

#Default components for Hybrid and Client devices
EXTRA_OECONF_append_hybrid = " --enable-trm"
EXTRA_OECONF_append_hybrid = " --enable-dtcp"
EXTRA_OECONF_append_hybrid = " --enable-snmp"
EXTRA_OECONF_append_client = " --enable-tr69"
EXTRA_OECONF_append_client = " --enable-netsrvmgr"

inherit autotools systemd pkgconfig

# Until the TDK scripts change, we have to manually install in ${TDK_TARGETDIR}
do_install_append () {
    install -d ${D}${TDK_TARGETDIR}
    install -d ${D}${TDK_TARGETDIR}/scripts
    install -d ${D}${TDK_TARGETDIR}/opensourcecomptest
    if [ "${TDK_IPK}" = "TRUE" ]; then
        install -d ${D}${TDK_TARGETDIR}/lib
        install -D -p -m 755 ${D}${bindir}/rdk_tdk_agent_process ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tst_iarmbus ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/DUMMYMgr ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/gen_single_event ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/gen_multiple_events ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tdk_mediapipelinetests ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tdk_apparmoraccess ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tdk_mediapipelinetests_trickplay ${D}${TDK_TARGETDIR}/
        if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
            install -D -p -m 755 ${D}${bindir}/Essos_TDKTestApp ${D}${TDK_TARGETDIR}/
            install -D -p -m 755 ${D}${bindir}/Westeros_TDKTestApp ${D}${TDK_TARGETDIR}/
        fi
        install -D -p -m 755 ${D}${libdir}/*.so* ${D}${TDK_TARGETDIR}/lib/
        rm -rf ${D}${libdir}/

    elif [ "${TDK_RDM}" = "TRUE" ]; then
        install -d ${D}${TDK_TARGETDIR}/lib
	install -d ${D}${systemd_unitdir}/system
        install -d ${D}${base_libdir}/rdk/
        install -D -p -m 755 ${D}${bindir}/rdk_tdk_agent_process ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tst_iarmbus ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/DUMMYMgr ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/gen_single_event ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/gen_multiple_events ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tdk_mediapipelinetests ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tdk_mediapipelinetests_trickplay ${D}${TDK_TARGETDIR}/
        install -D -p -m 755 ${D}${bindir}/tdk_apparmoraccess ${D}${TDK_TARGETDIR}/
        if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
            install -D -p -m 755 ${D}${bindir}/Essos_TDKTestApp ${D}${TDK_TARGETDIR}/
            install -D -p -m 755 ${D}${bindir}/Westeros_TDKTestApp ${D}${TDK_TARGETDIR}/
        fi
        install -m 0644 ${S}/tdk.service ${D}${systemd_unitdir}/system/tdk.service
        install -m 755 ${S}/tdkstartup.sh ${D}${base_libdir}/rdk/
        install -m 755 ${S}/tdkstop.sh ${D}${base_libdir}/rdk/
        rm -rf ${D}${bindir}/rdk_tdk_agent_process
        rm -rf ${D}${bindir}/tst_iarmbus
        rm -rf ${D}${bindir}/DUMMYMgr
        rm -rf ${D}${bindir}/gen_single_event
        rm -rf ${D}${bindir}/gen_multiple_events
        rm -rf ${D}${bindir}/tdk_mediapipelinetests
        rm -rf ${D}${bindir}/tdk_mediapipelinetests_trickplay
        rm -rf ${D}${bindir}/tdk_apparmoraccess
        if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
            rm -rf ${D}${bindir}/Essos_TDKTestApp
            rm -rf ${D}${bindir}/Westeros_TDKTestApp
        fi
    elif [ "${TDK_HWPerf_OPENSOURCE_TOOLS}" = "TRUE" ]; then
        install -d ${D}${base_libdir}/rdk/
        install -d ${D}${systemd_unitdir}/system
        ln -sf ${bindir}/rdk_tdk_agent_process ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tst_iarmbus ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/DUMMYMgr ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/gen_single_event ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/gen_multiple_events ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tdk_mediapipelinetests ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tdk_mediapipelinetests_trickplay ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tdk_apparmoraccess ${D}${TDK_TARGETDIR}/
        if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
            ln -sf ${bindir}/Essos_TDKTestApp ${D}${TDK_TARGETDIR}/
            ln -sf ${bindir}/Westeros_TDKTestApp ${D}${TDK_TARGETDIR}/
        fi
        install -m 0644 ${S}/tdk.service ${D}${systemd_unitdir}/system/tdk.service
        install -m 755 ${S}/tdkstartup.sh ${D}${base_libdir}/rdk/
        install -m 755 ${S}/tdkstop.sh ${D}${base_libdir}/rdk/
        install -m 755 ${S}/utilities/HWPerf_metric_parser.sh ${D}${TDK_TARGETDIR}/
        install -m 755 ${S}/utilities/HWPerf_metric_details.xml ${D}${TDK_TARGETDIR}/
        install -m 755 ${S}/utilities/TDK_HWPerfTools_Executor.sh ${D}${TDK_TARGETDIR}/
    else
        install -d ${D}${base_libdir}/rdk/
        install -d ${D}${systemd_unitdir}/system
        ln -sf ${bindir}/rdk_tdk_agent_process ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tst_iarmbus ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/DUMMYMgr ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/gen_single_event ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/gen_multiple_events ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tdk_mediapipelinetests ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tdk_mediapipelinetests_trickplay ${D}${TDK_TARGETDIR}/
        ln -sf ${bindir}/tdk_apparmoraccess ${D}${TDK_TARGETDIR}/
        if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
            ln -sf ${bindir}/Essos_TDKTestApp ${D}${TDK_TARGETDIR}/
            ln -sf ${bindir}/Westeros_TDKTestApp ${D}${TDK_TARGETDIR}/
        fi
        install -m 0644 ${S}/tdk.service ${D}${systemd_unitdir}/system/tdk.service
        install -m 755 ${S}/tdkstartup.sh ${D}${base_libdir}/rdk/
        install -m 755 ${S}/tdkstop.sh ${D}${base_libdir}/rdk/
    fi

    install -d ${D}${includedir}/rdk/tdk
    install -m 0644 ${S}/agent/include/*.h ${D}${includedir}/rdk/tdk
    install -m 0644 ${S}/agent/scripts/TDK_version.txt ${D}${TDK_TARGETDIR}/
    install -m 755 ${WORKDIR}/TDK.env ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/runSysStat.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/RemoveLogs.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/file_copy.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/PushLogs.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/uploadLogs.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/output_json_parser.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/agent/scripts/FreeUpTDKPorts.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/Spark_testrunner.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/Optimusprime_testrunner.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/Rdk_browser2.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/Ledmgr_testrunner.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/tdk_apparmor_tests.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/apparmor_profile.config ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/IARMBUS_stub/scripts/RunAppInBackground.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/system_sanity_check.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/sanity_check.config ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/system_sanity_check_before_reboot.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/system_sanity_check_after_reboot.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/system_sanity_check_eth_wifi_toggle_functionality.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/system_sanity_lightsleep_service_status.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/SystemUtil_stub/scripts/system_sanity_lightsleep_service_status_after_reboot.sh ${D}${TDK_TARGETDIR}/
    install -m 755 ${S}/Apparmor_Stub/scripts/tdk_sample.profile ${D}${TDK_TARGETDIR}/
    if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
        install -m 755 ${S}/FireboltCompliance_Validation/scripts/RunGraphicsTDKTest.sh ${D}${TDK_TARGETDIR}/
        install -m 755 ${S}/FireboltCompliance_Validation/scripts/ExecuteSuite.sh ${D}${TDK_TARGETDIR}/opensourcecomptest/
        install -m 755 ${S}/FireboltCompliance_Validation/scripts/SecurityTestTDK.sh ${D}${TDK_TARGETDIR}/
    fi
    #Incase of separate compilation of tdk using tdk_standalone distro , copy dependent libraries or binaries to ${D}
    if ${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone', 'true', 'false', d)}; then
        install -d ${D}/additional_libs
        install -d ${D}/additional_bins
        #json-rpc cpp libraries
        cp ${RECIPE_SYSROOT}/usr/lib/libjsonrpccpp*so* ${D}/additional_libs
        cp ${RECIPE_SYSROOT}/usr/lib/libmicrohttpd*so* ${D}/additional_libs
        cp ${RECIPE_SYSROOT}/usr/lib/libhiredis*so* ${D}/additional_libs
        #gst check libraries
        cp ${RECIPE_SYSROOT}/usr/lib/libgstcheck*so* ${D}/additional_libs
	#tinyxml2 library
	cp ${RECIPE_SYSROOT}/usr/lib/libtinyxml2*so* ${D}/additional_libs
        #waymetric app
        if ${@bb.utils.contains('DISTRO_FEATURES', 'enable_firebolt_compliance_tdk', 'true', 'false', d)}; then
            cp ${RECIPE_SYSROOT}/usr/lib/waymetric ${D}/additional_bins
        fi
    fi
}

do_create_tdk_package() {
    if ${@bb.utils.contains('DISTRO_FEATURES', 'tdk_standalone', 'true', 'false', d)}; then
        cd ${D}
        DATE=$(date +'%Y_%m_%d')
        PACKAGE_NAME="TDK_Package_${MACHINE}_${DATE}.tar.gz"
        tar -czvf $PACKAGE_NAME *
        rm -rf additional_libs
        rm -rf additional_bins
        mv $PACKAGE_NAME ../
    fi
}

addtask do_create_tdk_package after do_install before do_populate_sysroot

do_install_append_client() {
    install -m 755 ${S}/NetSrvMgr_stub/scripts/* ${D}${TDK_TARGETDIR}/scripts/
}

SYSTEMD_SERVICE_${PN} = "${@bb.utils.contains('DISTRO_FEATURES','ENABLE_IPK','','tdk.service',d)}"

#In both RDM and traditional scenarios, below startup script and service files will be part of tdk package only
FILES_${PN} = " \
    ${base_libdir}/rdk/* \
"
FILES_${PN} += "${@bb.utils.contains('DISTRO_FEATURES','ENABLE_IPK','',' ${systemd_unitdir}/system/tdk.service ',d)}"

#All artifacts will be part of tdk package when tdk_rdm distro is not present (in traditional tdk builds)
FILES_${PN} += "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_rdm', ' ', ' ${TDK_TARGETDIR}/* ${TDK_TARGETDIR}/scripts/* ${TDK_TARGETDIR}/opensourcecomptest/* ${bindir}/*  ${libdir}/*.so* ', d)"

#All artifacts will be packed in tdk-dl package when tdk_rdm distro is enabled
FILES_${PN}-dl = "${@bb.utils.contains('DISTRO_FEATURES', 'tdk_rdm', ' ${TDK_TARGETDIR}/* ${TDK_TARGETDIR}/scripts/* ${TDK_TARGETDIR}/opensourcecomptest/* ${bindir}/*  ${libdir}/*.so* /etc/* ', '', d)"


FILES_${PN}-dbg = " \
    ${TDK_TARGETDIR}/.debug \
    ${TDK_TARGETDIR}/scripts/.debug \
    ${prefix}/src/debug \
    ${bindir}/.debug \
    ${libdir}/.debug \
"
FILES_${PN}-dbg += "${@bb.utils.contains('DISTRO_FEATURES','ENABLE_IPK','${TDK_TARGETDIR}/lib/.debug','',d)}"

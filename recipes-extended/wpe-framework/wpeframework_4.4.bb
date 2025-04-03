SUMMARY = "Thunder Framework"
LIC_FILES_CHKSUM = "file://LICENSE;md5=85bcfede74b96d9a58c6ea5d4b607e58"

require include/thunder.inc


DEPENDS = "zlib wpeframework-tools-native rfc"
DEPENDS_append_libc-musl = " libexecinfo"
DEPENDS += "breakpad-wrapper"

# Need gst-svp-ext which is an abstracting lib for metadata
DEPENDS +=  "${@bb.utils.contains('DISTRO_FEATURES', 'rdk_svp', 'gst-svp-ext', '', d)}"

SRC_URI = "git://github.com/rdkcentral/Thunder.git;protocol=git;branch=R4_4;name=thunder"

SRCREV_thunder = "b81d0f079345739cc2d8ee142b3499be7e4e6b15"

#default patches for compiling thunder
SRC_URI += "file://wpeframework-init \
           file://wpeframework.service.in \
           file://WPEFramework.env \
           file://network_manager_migration.conf \
           file://handling_wpeprocess.conf \
           file://thunderHangRecovery.service \
           file://r4.4/Library_version_matched_with_release_tag.patch \
           file://r4.4/Remove_versioning_for_executables.patch \
           file://r4.4/wpeframework_version_r4.4.1.patch \
           file://r4.2/0001_Remove_DEBUG_Macro_Definition.patch \
           "

#Additional patches specific to Comcast
SRC_URI += "file://r4.4/0001-RDK-28534-Security-Agent-Utility-and-Logging.patch \
            file://r4.2/0003-OCDM-increase-RPC-comm-timeout.patch \
            file://r4.2/1011-WebSocket-CornerCase-BugFix-PR1632.patch \
            file://r4.2/wpeframework_added_optimization_flag_improvement.patch \
            file://r4.2/Assert_patch_Delia-66510.patch \
            file://r4.4/LLAMA-2254_fix_netlink_buffer_size_error.patch \
            file://r4.4/R4.3.2_Wait_for_Open_in_Communication_Channel.patch \
            file://r4.4/1001-Disable-MessageDispatcher-Enable-stderr.patch \
            file://r4.4/DELIA-64604-RialtoServer-crash.patch \
            file://r4.4/1002-Update-CMake-Module-Path.patch \
            file://r4.4/R4.4.1_downstream_clone_fix.patch \
            file://r4.2/0009-Use-CLOCK_MONOTONIC.patch \
            file://r4.2/RDKTV-15803-WPEFramework-crash-malloc-printerr.patch \
            file://r4.2/DELIA-54331-Do-not-set-the-receive-buffer.patch \
            file://r4.4/RDKTV-16992-Added_timeout-and-synchronisation-when-stopping-containers.patch \
            file://r4.4/Fix_DeadLock_In_PluginServer_Closed.patch \
            file://r4.4/WorkerPool_Increase.patch \
            file://r4.4/0001-WPEFramework-Regex-Removal-r4.4.1.patch \
            file://r4.4/0002_Add_INSTALLATION_as_Subsystem.patch \
            file://r4.4/JSON_Parsing_Escape_Sequence.patch \
            file://r4.4/crash_debug_callstack_R4_4.patch \
            file://r4.4/0001-Refernce-counted-Library-COMRPC-objects.patch \
            file://r4.4/wpeframework_persistentpathchanges.patch \
            file://r4.4/R4.4.1_Process_container_compilation_fix_PR-1376-1386-1441-1650.patch \
            file://r4.4/0001-DELIA-65784-Hibernation-fixes-for-R4.4.patch \
            file://r4.4/0001-Update-SocketServer.h-1619.patch \
            file://r4.4/Use_Legact_Alt_Based_On_ThunderTools_R4.4.3.patch \
            file://r4.4/1003-Remove-Recursive-Function-From-SmartLinkType.patch \
            file://r4.4/PR-1785-Reduce_scope_of_adminlock.patch \
            file://r4.4/PR-1751-Load-Library-ThunderR4.patch \
            file://r4.4/Enable_Thunder_Logging_R4.4.1.patch \
            file://r4.4/Thunder_Error_codes.patch \
            file://r4.4/Thunder_hung_SocketPort_close_DeleteChannel.patch \
            file://r4.4/0001-PR-1797.patch \
            file://thunderHangRecovery.patch \
            file://r4.4/001-PR1832-RDKTV-35315.patch \
            file://r4.4/Update-Trace-Level-Logging-Logic.patch \
            file://r4.4/0001-SmarkLink-Crash-Fix.patch \
           "

inherit systemd update-rc.d python3native add-version

WPEFRAMEWORK_PERSISTENT_PATH = "/opt/persistent/rdkservices"
WPEFRAMEWORK_SYSTEM_PREFIX = "OE"
WPEFRAMEWORK_PORT = "9998"
WPEFRAMEWORK_BINDING = "127.0.0.1"
WPEFRAMEWORK_IDLE_TIME = "0"
WPEFRAMEWORK_THREADPOOL_COUNT ?= "8"
WPEFRAMEWORK_EXIT_REASONS ?= "WatchdogExpired"

PACKAGECONFIG ?= " \
    release \
    virtualinput \
    websocket \
    "


PACKAGECONFIG_append = " ${@bb.utils.contains('DISTRO_FEATURES', 'thunder_startup_services', 'com pluginactivator', '', d)}"
PACKAGECONFIG_append = " sdnotify"

# Buildtype
# Maybe we need to couple this to a Yocto feature
PACKAGECONFIG[debug]          = "-DCMAKE_BUILD_TYPE=Debug,,"
PACKAGECONFIG[debugoptimized] = "-DCMAKE_BUILD_TYPE=DebugOptimized,,"
PACKAGECONFIG[releasesymbols] = "-DCMAKE_BUILD_TYPE=ReleaseSymbols,,"
PACKAGECONFIG[release]        = "-DCMAKE_BUILD_TYPE=Release,,"
PACKAGECONFIG[production]     = "-DCMAKE_BUILD_TYPE=Production,,"

PACKAGECONFIG[cyclicinspector]  = "-DTEST_CYCLICINSPECTOR=ON,-DTEST_CYCLICINSPECTOR=OFF,"
PACKAGECONFIG[provisionproxy]   = "-DPROVISIONPROXY=ON,-DPROVISIONPROXY=OFF,libprovision"
PACKAGECONFIG[testloader]       = "-DTEST_LOADER=ON,-DTEST_LOADER=OFF,"
PACKAGECONFIG[virtualinput]     = "-DVIRTUALINPUT=ON,-DVIRTUALINPUT=OFF,"
PACKAGECONFIG[bluetooth]        = "-DBLUETOOTH_SUPPORT=ON,-DBLUETOOTH_SUPPORT=OFF,"

PACKAGECONFIG[processcontainers]          = "-DPROCESSCONTAINERS=ON,-DPROCESSCONTAINERS=OFF,"
PACKAGECONFIG[processcontainers_dobby]    = "-DPROCESSCONTAINERS_DOBBY=ON,,dobby"

# FIXME
# The WPEFramework also needs limited Plugin info in order to determine what to put in the "resumes" configuration
# it feels a bit the other way around but lets set at least webserver and webkit
PACKAGECONFIG[websource]       = "-DPLUGIN_WEBSERVER=ON,,"
PACKAGECONFIG[webkitbrowser]   = "-DPLUGIN_WEBKITBROWSER=ON,,"
PACKAGECONFIG[websocket]       = "-DWEBSOCKET=ON,,"

PACKAGECONFIG[com] = "-DCOM=ON,,,"
PACKAGECONFIG[pluginactivator] = "-DBUILD_PLUGIN_ACTIVATOR=ON,,,"
PACKAGECONFIG[sdnotify] = ",,systemd,"

SRC_URI += "${@bb.utils.contains('PACKAGECONFIG', 'sdnotify', 'file://r4.2/R4-wpeframework-sd_notify.patch ', '', d)}"

# FIXME, determine this a little smarter
# Provision event is required for libprovision and provision plugin
# Location event is required for locationsync plugin
# Time event is required for timesync plugin
# Identifier event is required for Compositor plugin
# Internet event is provided by the LocationSync plugin
# WebSource event is provided by the WebServer plugin

WPEFRAMEWORK_EXTERN_EVENTS ?= "\
Decryption \
${@bb.utils.contains('PACKAGECONFIG', 'websource', 'WebSource ', '', d)}\
Location Time Internet Provisioning \
${@bb.utils.contains('DISTRO_FEATURES', 'thunder_security_disable', '', 'Security ', d)}\
"

EXTRA_OECMAKE += " \
    -DINSTALL_HEADERS_TO_TARGET=ON \
    -DEXTERN_EVENTS="${WPEFRAMEWORK_EXTERN_EVENTS}" \
    -DEXCEPTIONS_ENABLE=ON \  
    -DBUILD_SHARED_LIBS=ON \
    -DRPC=ON \
    -DBUILD_REFERENCE=${SRCREV} \
    -DTREE_REFERENCE=${SRCREV_thunder} \
    -DPORT=${WPEFRAMEWORK_PORT} \
    -DBINDING=${WPEFRAMEWORK_BINDING} \
    -DENABLED_TRACING_LEVEL=2 \
    -DPERSISTENT_PATH=${WPEFRAMEWORK_PERSISTENT_PATH} \
    -DSYSTEM_PREFIX=${WPEFRAMEWORK_SYSTEM_PREFIX} \
    -DIDLE_TIME=${WPEFRAMEWORK_IDLE_TIME} \
    -DTHREADPOOL_COUNT=${WPEFRAMEWORK_THREADPOOL_COUNT} \
    -DHIDE_NON_EXTERNAL_SYMBOLS=OFF \
    -DEXIT_REASONS=${WPEFRAMEWORK_EXIT_REASONS} \
    -DMESSAGING=ON \
    -DUMASK=001 \
"

EXTRA_OECMAKE += " -DLEGACY_CONFIG_GENERATOR=OFF"

do_install_append() {
    if ${@bb.utils.contains("DISTRO_FEATURES", "systemd", "true", "false", d)}
    then
        if ${@bb.utils.contains("MACHINE_FEATURES", "platformserver", "true", "false", d)}
        then
           extra_after=""
        elif ${@bb.utils.contains("PREFERRED_PROVIDER_virtual/egl", "broadcom-refsw", "true", bb.utils.contains("PREFERRED_PROVIDER_virtual/egl", "broadcom-ursr", "true", "false", d), d)}
        then
           extra_after="nxserver.service"
        fi
        extra_after="${extra_after} ${WAYLAND_COMPOSITOR}"
        install -d ${D}${systemd_unitdir}/system
        sed -e "s|@EXTRA_AFTER@|${extra_after}|g" < ${WORKDIR}/wpeframework.service.in > ${D}${systemd_unitdir}/system/wpeframework.service
    else
        install -d ${D}${sysconfdir}/init.d
        install -m 0755 ${WORKDIR}/wpeframework-init ${D}${sysconfdir}/init.d/wpeframework
    fi

    install -d ${D}${sysconfdir}/wpeframework
    install -m 0644 ${WORKDIR}/WPEFramework.env ${D}${sysconfdir}/wpeframework
    install -d ${D}${systemd_unitdir}/system/wpeframework.service.d
    install -m 0644 ${WORKDIR}/network_manager_migration.conf ${D}${systemd_unitdir}/system/wpeframework.service.d
    install -m 0644 ${WORKDIR}/handling_wpeprocess.conf ${D}${systemd_unitdir}/system/wpeframework.service.d
    install -m 0644 ${WORKDIR}/thunderHangRecovery.service ${D}${systemd_unitdir}/system
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/build/thunderHangRecovery ${D}${bindir}

}

do_install_append() {
    if [ "${@bb.utils.contains('PACKAGECONFIG', 'sdnotify', 'true', 'false', d)}" = "true" ]; then
        sed -i -e 's/\[Service\]/\[Service\]\nType=notify/' ${D}${systemd_system_unitdir}/wpeframework.service
    fi
}

SYSTEMD_SERVICE_${PN} = "wpeframework.service"
SYSTEMD_SERVICE_${PN} += "thunderHangRecovery.service"

# ----------------------------------------------------------------------------

PACKAGES =+ "${PN}-initscript"

FILES_${PN}-initscript = "${sysconfdir}/init.d/wpeframework"

FILES_SOLIBSDEV = ""
FILES_${PN} += "${libdir}/*.so ${datadir}/WPEFramework/* ${PKG_CONFIG_DIR}/*.pc"
FILES_${PN} += "${includedir}/cdmi.h"
FILES_${PN} += "${systemd_unitdir}/system/wpeframework.service.d/network_manager_migration.conf"
FILES_${PN} += "${systemd_unitdir}/system/wpeframework.service.d/handling_wpeprocess.conf"
FILES_${PN} += "${systemd_unitdir}/system/thunderHangRecovery.service"
FILES_${PN}-dev += "${libdir}/cmake/*"
FILES_${PN}-dbg += "${libdir}/wpeframework/proxystubs/.debug/"

# ----------------------------------------------------------------------------

INITSCRIPT_PACKAGES = "${PN}-initscript"
INITSCRIPT_NAME_${PN}-initscript = "wpeframework"

# If WPE Framework is enabled as distro feature, start earlier. Assuming packagegroup-wpe-boot is used and we're in control for the network
WPEFRAMEWORK_START = "${@bb.utils.contains('DISTRO_FEATURES', 'wpeframework', '40', '80', d)}"

INITSCRIPT_PARAMS_${PN}-initscript = "defaults ${WPEFRAMEWORK_START} 24"

RRECOMMENDS_${PN} = "${PN}-initscript"

# ----------------------------------------------------------------------------

INSANE_SKIP_${PN} += "dev-so"
INSANE_SKIP_${PN}-dbg += "dev-so"

# ----------------------------------------------------------------------------

RDEPENDS_${PN}_rpi = "userland"
RDEPENDS_${PN} += "${@bb.utils.contains('DISTRO_FEATURES', 'rdk_svp', 'gst-svp-ext', '', d)}"

# Should be able to remove this when generic rdk_svp flag is added to Xi6 and XG1v4 product-config .inc files
RDEPENDS_${PN} += "${@bb.utils.contains('DISTRO_FEATURES', 'sage_svp', 'gst-svp-ext', '', d)}"

RDEPENDS_${PN}_append_rpi = " ${@bb.utils.contains('DISTRO_FEATURES', 'vc4graphics', '', 'userland', d)}"

# Ensure we'll get the Thunder version  into the versions.txt file part of the build image
do_add_version () {
    echo "WPEFRAMEWORK-VERSION=${THUNDER_RELEASE_TAG_NAME}" > ${EXTRA_VERSIONS_PATH}/${PN}.txt
}


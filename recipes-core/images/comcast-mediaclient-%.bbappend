# Turn off autostart if launching from systemd
ROOTFS_POSTPROCESS_COMMAND += "${@bb.utils.contains('DISTRO_FEATURES', 'thunder_startup_services', 'thunder_services_autostart_patch; ','',d)}"
# Binding to 0.0.0.0 should be allowed only for VBN images
ROOTFS_POSTPROCESS_COMMAND += "${@bb.utils.contains('IMAGE_FEATURES', 'vbn', 'wpeframework_binding_patch; ','',d)}"


thunder_services_autostart_patch() {
   find  ${IMAGE_ROOTFS}/etc/WPEFramework/plugins/ -type f | xargs sed -i -r 's/"autostart"[[:space:]]*:[[:space:]]*true/"autostart":false/g'
}

wpeframework_binding_patch(){
    sed -i "s/127.0.0.1/0.0.0.0/g" ${IMAGE_ROOTFS}/etc/WPEFramework/config.json
}

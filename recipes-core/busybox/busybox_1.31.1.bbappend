FILESEXTRAPATHS_prepend := "${THISDIR}/busybox:"
SRC_URI_append = " file://busybox-udhcpc-vendor-option-support.patch"

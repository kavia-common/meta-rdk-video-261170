EXTRA_OECONF_append = " --enable-iarmbusSupport=yes --enable-rdkv=yes"

DEPENDS_append = " iarmmgrs iarmbus"
LDFLAGS_append = " -lIARMBus"

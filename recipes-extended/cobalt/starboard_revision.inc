STARBOARD_SRC_URI = "${CMF_GIT_ROOT}/rdk/components/generic/cobalt"

# Jan 11, 2023
STARBOARD_SRCREV = "${@bb.utils.contains('DISTRO_FEATURES', 'cobalt-24', '293b1f15c324aa40d029f2f167660916be9037bd', 'affc27e4da38a28b3c543b7a22065ee2fa2dd435', d)}"

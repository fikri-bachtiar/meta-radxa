DESCRIPTION = "Linux kernel for RockPi-S"

inherit kernel
inherit python3native
require recipes-kernel/linux/linux-yocto.inc

# We need mkimage for the overlays
DEPENDS += "openssl-native u-boot-mkimage-radxa-native"

do_compile[depends] += "u-boot-mkimage-radxa-native:do_populate_sysroot"

HOSTLDFLAGS:append = " -L${STAGING_LIBDIR_NATIVE} -Wl,-rpath-link,${STAGING_LIBDIR_NATIVE} -Wl,-rpath,${STAGING_LIBDIR_NATIVE}"
HOST_EXTRACFLAGS += "-I${STAGING_INCDIR_NATIVE}"
HOST_LOADLIBES += "-L${STAGING_LIBDIR_NATIVE} -lcrypto"

# Set source directory
S = "${WORKDIR}/git"

SRC_URI = " \
	git://github.com/radxa/kernel.git;branch=stable-4.4-rockpis;protocol=https; \
    file://0004-fix-compilation-error-gcc10.patch \
"

SRCREV = "6b7accbc999b6caa8ef603b9d904c99694d0bf41"
LINUX_VERSION = "4.4.143"

LINUX_VERSION_EXTENSION = ""
PR = "r1"
PV = "${LINUX_VERSION}"

COMPATIBLE_MACHINE = "(rk3036|rk3066|rk3288|rk3328|rk3399|rk3308)"

# Use rockchip defconfig from kernel source
KBUILD_DEFCONFIG = "rk3308_linux_defconfig"

KERNEL_EXTRA_ARGS:append = " -Wno-error"

do_configure() {
    oe_runmake -C ${S} O=${B} ${KBUILD_DEFCONFIG}
}

do_compile:append() {
    oe_runmake dtbs
}

do_patch:append() {
    for s in `grep -rIl python ${S}/scripts`; do
        sed -i -e '1s|^#!.*python[23]*|#!/usr/bin/env ${PYTHON_PN}|' $s
    done
}

do_deploy:append() {
    install -d ${DEPLOYDIR}/overlays
    install -m 644 ${B}/arch/arm64/boot/dts/rockchip/overlay/* ${DEPLOYDIR}/overlays || true
}
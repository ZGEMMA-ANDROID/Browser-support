SUMMARY = "Prebuilt Cobalt 25 browser for HiSilicon Hi3798MV200 Mali receivers"
LICENSE = "CLOSED"
PR = "r1"

COMPATIBLE_MACHINE = "^hi-mali$"
PACKAGE_ARCH = "${MACHINE_ARCH}"

# The archive contains an ARM hard-float MV200 loader and HAL. Other Mali
# chipsets or SDKs need a matching runtime archive and dependency mapping.
python () {
    if d.getVar("HICHIPSET") != "3798mv200":
        raise bb.parse.SkipRecipe("This Cobalt runtime requires Hi3798MV200")
    if d.getVar("TARGET_ARCH") != "arm" or not bb.utils.contains(
        "TUNE_FEATURES", "cortexa15 neon vfpv4 callconvention-hard", True, False, d
    ):
        raise bb.parse.SkipRecipe("This Cobalt runtime requires the Cortex-A15 ARM hard-float tune")
    if not (d.getVar("COBALT_HILOADER_BUILD_DEPENDS") or "").strip():
        raise bb.parse.SkipRecipe("This machine has no matching Cobalt HiSilicon SDK libraries")
}

# Keep the download URL stable when the default branch moves.
COBALT_PREBUILT_URI ?= "https://raw.githubusercontent.com/ZGEMMA-ANDROID/Browser-support/cobalt-25.40-r1-hi-mali/cobalt/cobalt-hisilicon-mv200-25.40-r1.tar.gz"
COBALT_PREBUILT_SHA256 ?= "bf274d257d0f2d5a7bc4b4d3ceb6423c152d87c7256be8d74f9cd4712a6f3df2"

SRC_URI = "${COBALT_PREBUILT_URI};downloadfilename=cobalt-hisilicon-mv200-${PV}-${PR}.tar.gz;name=cobalt;subdir=cobalt-prebuilt"
SRC_URI[cobalt.sha256sum] = "${COBALT_PREBUILT_SHA256}"
S = "${UNPACKDIR}/cobalt-prebuilt"

DEPENDS = "glib-2.0 jpeg ${COBALT_HILOADER_BUILD_DEPENDS}"
RDEPENDS:${PN} = "ca-certificates python3-core python3-json python3-netclient python3-netserver ffmpeg ${COBALT_HILOADER_RDEPENDS}"
RCONFLICTS:${PN} = "cobalt-core cobalt-hiloader"

INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INSANE_SKIP:${PN} += "already-stripped ldflags"

do_install() {
    install -d "${D}${bindir}" "${D}${libdir}/cobalt" \
        "${D}${libdir}/hisilicon" "${D}${datadir}/cobalt"
    install -m 0755 "${S}${bindir}/cobalt-loader" "${S}${bindir}/run-cobalt" \
        "${D}${bindir}/"
    install -m 0755 "${S}${libdir}/hisilicon/libhal.so" \
        "${S}${libdir}/hisilicon/libteec.so" "${D}${libdir}/hisilicon/"
    cp -a --no-preserve=ownership "${S}${libdir}/cobalt/." "${D}${libdir}/cobalt/"
    cp -a --no-preserve=ownership "${S}${datadir}/cobalt/." "${D}${datadir}/cobalt/"
}

FILES:${PN} += "${libdir}/cobalt ${libdir}/hisilicon/libhal.so \
    ${libdir}/hisilicon/libteec.so ${datadir}/cobalt"

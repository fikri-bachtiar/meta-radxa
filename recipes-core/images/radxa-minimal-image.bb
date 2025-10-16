SUMMARY = "Minimal image for Radxa boards"

IMAGE_FEATURES += "splash"

LICENSE = "MIT"

inherit core-image features_check extrausers

# let's make sure we have a good image..
REQUIRED_DISTRO_FEATURES = "pam systemd"

CORE_IMAGE_BASE_INSTALL += " \
    kernel-modules \
"

# Use relative paths for user modifications
EXTRA_USERS_PARAMS = "\
    usermod -p '$(openssl passwd -6 rock)' root; \
    useradd -p '$(openssl passwd -6 rock)' rock; \
"
#include <jni.h>
#include <android/log.h>
#include <fcntl.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <string>

#define LOG_TAG "MrIOSLab"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

static uint32_t rd_be32(const uint8_t* p) {
    return (uint32_t(p[0]) << 24) | (uint32_t(p[1]) << 16) |
           (uint32_t(p[2]) << 8)  | uint32_t(p[3]);
}

static uint32_t rd_le32(const uint8_t* p) {
    return uint32_t(p[0]) | (uint32_t(p[1]) << 8) |
           (uint32_t(p[2]) << 16) | (uint32_t(p[3]) << 24);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_mrandri_ioslab_MainActivity_inspectImage(
        JNIEnv* env, jobject /*thiz*/, jstring jpath) {
    const char* path = env->GetStringUTFChars(jpath, nullptr);
    int fd = open(path, O_RDONLY);
    env->ReleaseStringUTFChars(jpath, path);
    if (fd < 0) return env->NewStringUTF("ERR: open failed");

    struct stat st {};
    if (fstat(fd, &st) != 0 || st.st_size < 16) {
        close(fd);
        return env->NewStringUTF("ERR: fstat/size");
    }

    size_t sz = static_cast<size_t>(st.st_size);
    void* map = mmap(nullptr, sz, PROT_READ, MAP_PRIVATE, fd, 0);
    close(fd);
    if (map == MAP_FAILED) return env->NewStringUTF("ERR: mmap failed");

    const auto* b = static_cast<const uint8_t*>(map);
    uint32_t be = rd_be32(b);
    uint32_t le = rd_le32(b);

    const char* kind = "UNKNOWN_BLOB";
    if (be == 0xCAFEBABE || be == 0xBEBAFECA) kind = "FAT_UNIVERSAL";
    else if (le == 0xFEEDFACE || be == 0xFEEDFACE) kind = "MACHO_32";
    else if (le == 0xFEEDFACF || be == 0xFEEDFACF) kind = "MACHO_64";
    else if (std::memcmp(b, "3gmI", 4) == 0 || std::memcmp(b, "Img3", 4) == 0) kind = "IOS_IMG3";

    char out[256];
    std::snprintf(out, sizeof(out), "OK: type=%s size=%zu magic=0x%08X", kind, sz, be);
    LOGI("%s", out);

    munmap(map, sz);
    return env->NewStringUTF(out);
}

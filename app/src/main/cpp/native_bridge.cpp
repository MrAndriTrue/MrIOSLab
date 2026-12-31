#include <jni.h>
#include <android/log.h>
#include <fcntl.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>
#include <cstdint>
#include <cstdio>
#include <cstring>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "MrIOSLab", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "MrIOSLab", __VA_ARGS__)

extern "C"
JNIEXPORT jstring JNICALL
Java_com_mrandri_ioslab_NativeBridge_inspectImage(
        JNIEnv* env, jobject /*thiz*/, jstring jpath) {
    const char* path = env->GetStringUTFChars(jpath, nullptr);
    int fd = open(path, O_RDONLY);
    if (fd < 0) {
        LOGE("open() failed for %s", path);
        env->ReleaseStringUTFChars(jpath, path);
        return env->NewStringUTF("ERR: cannot open image");
    }

    struct stat st{};
    if (fstat(fd, &st) != 0 || st.st_size < 16) {
        close(fd);
        env->ReleaseStringUTFChars(jpath, path);
        return env->NewStringUTF("ERR: invalid or empty image");
    }

    void* addr = mmap(nullptr, 4096, PROT_READ, MAP_PRIVATE, fd, 0);
    close(fd);
    env->ReleaseStringUTFChars(jpath, path);

    if (addr == MAP_FAILED) {
        LOGE("mmap() failed");
        return env->NewStringUTF("ERR: mmap failed");
    }

    const auto* b = static_cast<const uint8_t*>(addr);
    uint32_t magic = (static_cast<uint32_t>(b[0]) << 24) |
                     (static_cast<uint32_t>(b[1]) << 16) |
                     (static_cast<uint32_t>(b[2]) << 8)  |
                     static_cast<uint32_t>(b[3]);

    char out[256];
    std::snprintf(out, sizeof(out),
                  "OK: size=%lld bytes, magic=0x%08X",
                  static_cast<long long>(st.st_size), magic);
    LOGI("%s", out);

    munmap(addr, 4096);
    return env->NewStringUTF(out);
}

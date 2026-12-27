#include "menu.h"
#include <rawfile/raw_file.h>
#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <unistd.h>

// Raw resources may be compressed in the HAP. Read in bounded chunks on the game thread.
typedef struct { FILE *loose; RawFile *raw; } Input;
static bool read_all(Input *file, void *data, size_t size) {
    if (file->loose) return fread(data,1,size,file->loose)==size;
    while (size) {
        int got = OH_ResourceManager_ReadRawFile(file->raw, data, size);
        if (got<=0 || (size_t)got>size) return false;
        size-=got;
        data=(char *)data+got;
    }
    return true;
}

static bool ensure_dir(const char *path) {
    return mkdir(path,0700)==0 || errno==EEXIST;
}

static bool unpack(Input *file, const char *root, bool regent, uint32_t expected) {
    char path[1024];
    uint32_t header, n, size;
    if (!read_all(file,&header,4) || header!=0x02340001) return false;
    int prefix=snprintf(path,sizeof(path),"%s/assets/",root);
    if (prefix<=0 || prefix>=sizeof(path)-1) return false;
    uint32_t count=0;
    while (read_all(file,&n,4)) {
        if (!n) {
            LOG("Extracted %{public}u files, expected %{public}u",count,expected);
            return count==expected;
        }
        if (count>=expected || n>=sizeof(path)-prefix || !read_all(file,&size,4) ||
            !read_all(file,path+prefix,n)) return false;
        path[prefix+n]=0;
        char *name=path+prefix;
        if (strlen(name)!=n || name[0]=='/' || strstr(name,"..") || strchr(name,'\\')) return false;
        if (regent && strncmp(name,"sts2_regent/",12)!=0) return false;
        for(char *s=name; (s=strchr(s,'/')); ++s) {
            *s=0;
            if (!ensure_dir(path)) return false;
            *s='/';
        }
        FILE *out=fopen(path,"wb");
        if (!out) return false;
        char buf[65536];
        while (size) {
            size_t step=size>sizeof(buf)?sizeof(buf):size;
            if (!read_all(file,buf,step) || fwrite(buf,1,step,out)!=step) {
                fclose(out);
                return false;
            }
            size-=step;
        }
        if (fclose(out)) return false;
        count++;
    }
    return false;
}

static bool base_assets(NativeResourceManager *mgr,const char *dir) {
    char path[1024];
    if (!ensure_dir(dir)) return false;
    snprintf(path,sizeof(path),"%s/preferences",dir);
    if (!ensure_dir(path)) return false;
    snprintf(path,sizeof(path),"%s/preferences/STSGameplaySettings",dir);
    FILE *prefs=fopen(path,"wx");
    if (prefs) {
        fputs("{\"LANGUAGE\":\"ZHS\"}",prefs);
        fclose(prefs);
    }
    snprintf(path,sizeof(path),"%s/assets",dir);
    if (!ensure_dir(path)) return false;
    snprintf(path,sizeof(path),"%s/assets/.complete-66a83e62-v1",dir);
    if (!access(path,F_OK)) return true;
    LOG("Installing v2.3.4 assets");
    char blob[1024];
    snprintf(blob,sizeof(blob),"%s/desktop.bin",dir);
    Input file={.loose=fopen(blob,"rb")};
    if (!file.loose) file.raw=OH_ResourceManager_OpenRawFile(mgr,"desktop.bin");
    if (!file.loose && !file.raw) { LOG("Missing desktop.bin in filesDir");return false; }
    bool ok=unpack(&file,dir,false,3412);
    if (file.loose) fclose(file.loose);
    if (file.raw) OH_ResourceManager_CloseRawFile(file.raw);
    if (!ok) return false;
    FILE *marker=fopen(path,"wb");
    return marker && fclose(marker)==0;
}

static bool regent_assets(Input *file, const char *dir) {
    // Read only the pack prefix on a cache hit. Workshop version alone doesn't
    // identify bundled overrides such as the Sovereign Blade textures.
    char tag[4];
    uint32_t expected;
    unsigned char digest[32], cached[32];
    if (!read_all(file,tag,sizeof(tag)) || memcmp(tag,"RG01",4) ||
        !read_all(file,&expected,sizeof(expected)) || !expected ||
        !read_all(file,digest,sizeof(digest))) return false;
    char path[1024];
    int len=snprintf(path,sizeof(path),"%s/assets/.complete-regent",dir);
    if (len<0 || (size_t)len>=sizeof(path)) return false;
    FILE *marker=fopen(path,"rb");
    if (marker) {
        bool match=fread(cached,1,sizeof(cached),marker)==sizeof(cached) &&
                   memcmp(cached,digest,sizeof(digest))==0;
        fclose(marker);
        if (match) return true;
    }
    // Invalidate before overwriting files. A failed or interrupted extraction
    // leaves an empty marker and is retried at the next launch.
    marker=fopen(path,"wb");
    if (!marker) return false;
    bool ok=unpack(file,dir,true,expected) &&
            fwrite(digest,1,sizeof(digest),marker)==sizeof(digest);
    return fclose(marker)==0 && ok;
}

bool menu_assets(NativeResourceManager *mgr,const char *dir) {
    if (!base_assets(mgr,dir)) return false;
    Input file={.raw=OH_ResourceManager_OpenRawFile(mgr,"regent-0.1.34.bin")};
    if (!file.raw) { LOG("Missing regent-0.1.34.bin");return false; }
    bool ok=regent_assets(&file,dir);
    OH_ResourceManager_CloseRawFile(file.raw);
    return ok;
}

# POSIX GNU Makefile for cross-compiling SWT Win32 JNI DLLs (x86_64 & aarch64)
# on Linux using LLVM clang-cl + llvm-rc + lld-link + xwin MSVC/Windows SDK sysroot.

include make_common.mak

TARGET_ARCH ?= x86_64
ifeq ($(TARGET_ARCH),aarch64)
  LLVM_TRIPLE  = aarch64-pc-windows-msvc
  LINK_MACHINE = arm64
  XWIN_ARCH    = aarch64
else
  LLVM_TRIPLE  = x86_64-pc-windows-msvc
  LINK_MACHINE = x64
  XWIN_ARCH    = x86_64
endif

XWIN_DIR     ?= /opt/xwin
WIN_JDK_HOME ?= /opt/win-jdk/$(TARGET_ARCH)
OUTPUT_DIR   ?= .

CLANG_CL ?= clang --driver-mode=cl
LLD_LINK ?= lld-link
LLVM_RC  ?= llvm-rc

SWT_PREFIX  = swt
WS_PREFIX   = win32
SWT_VERSION = $(maj_ver)$(min_ver)r$(rev)

SWT_LIB       = $(SWT_PREFIX)-$(WS_PREFIX)-$(SWT_VERSION).dll
OSVERSION_LIB = swt-osversion-$(WS_PREFIX)-$(SWT_VERSION).dll
GDIP_LIB      = swt-gdip-$(WS_PREFIX)-$(SWT_VERSION).dll
AWT_LIB       = swt-awt-$(WS_PREFIX)-$(SWT_VERSION).dll
WGL_LIB       = swt-wgl-$(WS_PREFIX)-$(SWT_VERSION).dll

ALL_DLLS = $(OSVERSION_LIB) $(SWT_LIB) $(AWT_LIB) $(GDIP_LIB) $(WGL_LIB)

CASE_SHIM_DIR ?= ./win-case-shims

SYS_INCLUDES = \
  /imsvc "$(CASE_SHIM_DIR)" \
  /imsvc "$(XWIN_DIR)/crt/include" \
  /imsvc "$(XWIN_DIR)/sdk/include/ucrt" \
  /imsvc "$(XWIN_DIR)/sdk/include/um" \
  /imsvc "$(XWIN_DIR)/sdk/include/shared" \
  /imsvc "$(XWIN_DIR)/sdk/include/winrt"

RC_INCLUDES = \
  -I"$(CASE_SHIM_DIR)" \
  -I"$(XWIN_DIR)/crt/include" \
  -I"$(XWIN_DIR)/sdk/include/ucrt" \
  -I"$(XWIN_DIR)/sdk/include/um" \
  -I"$(XWIN_DIR)/sdk/include/shared"

SYS_LIBPATHS = \
  -libpath:"$(XWIN_DIR)/crt/lib/$(XWIN_ARCH)" \
  -libpath:"$(XWIN_DIR)/sdk/lib/ucrt/$(XWIN_ARCH)" \
  -libpath:"$(XWIN_DIR)/sdk/lib/um/$(XWIN_ARCH)"

CFLAGS = --target=$(LLVM_TRIPLE) -nologo -O1 -MT -DNDEBUG -DUNICODE -D_UNICODE -DJNI64 -DUSE_ASSEMBLER \
  -Wno-everything \
  $(SYS_INCLUDES) \
  -I"$(WIN_JDK_HOME)/include" \
  -I"$(WIN_JDK_HOME)/include/win32" \
  -I.

LDFLAGS_COMMON = -nologo -dll -incremental:no -machine:$(LINK_MACHINE) $(SYS_LIBPATHS)

GUILIBS = kernel32.lib ws2_32.lib mswsock.lib advapi32.lib user32.lib gdi32.lib comdlg32.lib winspool.lib
OLELIBS = ole32.lib uuid.lib oleaut32.lib $(GUILIBS)
SWTLIBS = comctl32.lib shell32.lib imm32.lib oleacc.lib usp10.lib \
          wininet.lib shlwapi.lib uxtheme.lib propsys.lib urlmon.lib \
          msimg32.lib dwmapi.lib

SWT_OBJS = swt.obj callback.obj c.obj c_stats.obj \
           os.obj os_structs.obj os_custom.obj os_stats.obj \
           com_structs.obj com.obj com_stats.obj com_custom.obj
OSVERSION_OBJS = osversion.obj osversion_structs.obj osversion_stats.obj
GDIP_OBJS = gdip.obj gdip_structs.obj gdip_stats.obj gdip_custom.obj
AWT_OBJS = swt_awt.obj
WGL_OBJS = wgl.obj wgl_structs.obj wgl_stats.obj

all: $(ALL_DLLS)

%.obj: %.c
	$(CLANG_CL) $(CFLAGS) /c $< /Fo$@

%.obj: %.cpp
	$(CLANG_CL) $(CFLAGS) /EHsc /c $< /Fo$@

define compile_rc
	clang --target=$(LLVM_TRIPLE) -E -P -xc -DRC_INVOKED -DNDEBUG \
		-DSWT_ORG_FILENAME=\"$(2)\" $(RC_INCLUDES) -I. $(1) -o $(1).pp.rc
	$(LLVM_RC) /nologo /FO $(3) $(1).pp.rc
	rm -f $(1).pp.rc
endef

swt.res: swt.rc
	$(call compile_rc,swt.rc,$(SWT_LIB),swt.res)

swt_osversion.res: swt_osversion.rc
	$(call compile_rc,swt_osversion.rc,$(OSVERSION_LIB),swt_osversion.res)

swt_gdip.res: swt_gdip.rc
	$(call compile_rc,swt_gdip.rc,$(GDIP_LIB),swt_gdip.res)

swt_awt.res: swt_awt.rc
	$(call compile_rc,swt_awt.rc,$(AWT_LIB),swt_awt.res)

swt_wgl.res: swt_wgl.rc
	$(call compile_rc,swt_wgl.rc,$(WGL_LIB),swt_wgl.res)

$(SWT_LIB): $(SWT_OBJS) swt.res
	$(LLD_LINK) $(LDFLAGS_COMMON) -out:$@ $(SWT_OBJS) swt.res $(OLELIBS) $(SWTLIBS)

$(OSVERSION_LIB): $(OSVERSION_OBJS) swt_osversion.res
	$(LLD_LINK) $(LDFLAGS_COMMON) -out:$@ $(OSVERSION_OBJS) swt_osversion.res $(GUILIBS)

$(GDIP_LIB): $(GDIP_OBJS) swt_gdip.res
	$(LLD_LINK) $(LDFLAGS_COMMON) -out:$@ $(GDIP_OBJS) swt_gdip.res $(GUILIBS) gdiplus.lib

$(AWT_LIB): $(AWT_OBJS) swt_awt.res
	$(LLD_LINK) $(LDFLAGS_COMMON) -out:$@ $(AWT_OBJS) swt_awt.res $(GUILIBS) "$(WIN_JDK_HOME)/lib/jawt.lib"

$(WGL_LIB): $(WGL_OBJS) swt_wgl.res
	$(LLD_LINK) $(LDFLAGS_COMMON) -out:$@ $(WGL_OBJS) swt_wgl.res $(GUILIBS) opengl32.lib

install: all
	cp -f $(ALL_DLLS) "$(OUTPUT_DIR)/"

clean:
	rm -f *.obj *.res *.dll *.lib *.exp *.pp.rc

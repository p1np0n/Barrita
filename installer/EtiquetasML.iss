; Script de Inno Setup para el instalador de Windows de "Etiquetas ML".
; Lo compila el workflow .github/workflows/build-windows.yml, pero también se
; puede compilar a mano: instalá Inno Setup 6, generá dist\EtiquetasML.exe con
; PyInstaller (ver README) y corré:  ISCC /DMyAppVersion=1.0.0 installer\EtiquetasML.iss

#ifndef MyAppVersion
  #define MyAppVersion "0.0.0"
#endif
#define MyAppName "Etiquetas ML"
#define MyAppExeName "EtiquetasML.exe"

[Setup]
; AppId identifica la app para que una versión nueva actualice a la anterior
; en vez de instalarse al lado. No lo cambies entre versiones.
AppId={{EAEE78F7-D9F6-4F78-8004-303AC9C6B6D5}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher=p1np0n
AppPublisherURL=https://github.com/p1np0n/Barrita
AppSupportURL=https://github.com/p1np0n/Barrita/issues
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
OutputDir=..\dist
OutputBaseFilename=EtiquetasML-Setup-{#MyAppVersion}
UninstallDisplayIcon={app}\{#MyAppExeName}
LicenseFile=..\LICENSE
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesInstallIn64BitMode=x64compatible
; Instala solo para el usuario actual (sin pedir permisos de administrador),
; salvo que el usuario elija "para todos" en el diálogo inicial.
PrivilegesRequired=lowest
PrivilegesRequiredOverridesAllowed=dialog

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "desktopicon"; Description: "Crear un acceso directo en el escritorio"; GroupDescription: "Accesos directos:"

[Files]
Source: "..\dist\{#MyAppExeName}"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\README.md"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\LICENSE"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{autoprograms}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "Abrir {#MyAppName}"; Flags: nowait postinstall skipifsilent

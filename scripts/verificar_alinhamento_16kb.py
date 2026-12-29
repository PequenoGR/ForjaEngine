#!/usr/bin/env python3
"""Verifica o alinhamento de 16 KB das bibliotecas nativas dentro do APK.

Confere duas coisas para cada arquivo .so em lib/:
1. ELF64 little-endian com todos os segmentos PT_LOAD usando p_align >= 16384.
2. Entrada armazenada sem compressao no ZIP e com os dados alinhados em 16384 bytes.
"""

import io
import struct
import sys
import zipfile

PAGE_16KB = 16384
PT_LOAD = 1


def check_elf(name, data):
    if len(data) < 64 or data[:4] != b"\x7fELF":
        raise ValueError(f"{name}: nao e um arquivo ELF")
    elf_class = data[4]
    elf_data = data[5]
    if elf_class != 2 or elf_data != 1:
        raise ValueError(
            f"{name}: esperado ELF64 little-endian (class={elf_class}, data={elf_data}); "
            "bibliotecas de ABI 32 bits nao sao suportadas (use abiFilters arm64-v8a)"
        )
    e_phoff = struct.unpack_from("<Q", data, 32)[0]
    e_phentsize = struct.unpack_from("<H", data, 54)[0]
    e_phnum = struct.unpack_from("<H", data, 56)[0]
    if e_phentsize < 56:
        raise ValueError(f"{name}: tamanho de entrada de programa invalido ({e_phentsize})")
    if e_phoff + e_phentsize * e_phnum > len(data):
        raise ValueError(f"{name}: tabela de cabecalhos de programa fora do arquivo")
    loads = 0
    min_align = None
    for index in range(e_phnum):
        offset = e_phoff + index * e_phentsize
        p_type = struct.unpack_from("<I", data, offset)[0]
        if p_type != PT_LOAD:
            continue
        p_align = struct.unpack_from("<Q", data, offset + 48)[0]
        loads += 1
        if min_align is None or p_align < min_align:
            min_align = p_align
        if p_align < PAGE_16KB:
            raise ValueError(
                f"{name}: segmento PT_LOAD {index} com p_align={p_align} (< {PAGE_16KB})"
            )
    if loads == 0:
        raise ValueError(f"{name}: nenhum segmento PT_LOAD encontrado")
    return loads, min_align


def verify_apk(path):
    with open(path, "rb") as handle:
        raw = handle.read()
    with zipfile.ZipFile(io.BytesIO(raw)) as archive:
        names = [
            name
            for name in archive.namelist()
            if name.startswith("lib/") and name.endswith(".so")
        ]
        if not names:
            raise ValueError("nenhuma biblioteca .so encontrada em lib/ no APK")
        for name in sorted(names):
            info = archive.getinfo(name)
            data = archive.read(info)
            loads, min_align = check_elf(name, data)
            if info.compress_type != zipfile.ZIP_STORED:
                raise ValueError(
                    f"{name}: armazenado comprimido no APK (compress_type={info.compress_type})"
                )
            header_offset = info.header_offset
            if header_offset + 30 > len(raw) or raw[header_offset:header_offset + 4] != b"PK\x03\x04":
                raise ValueError(f"{name}: cabecalho local do ZIP invalido")
            name_length, extra_length = struct.unpack_from("<HH", raw, header_offset + 26)
            data_offset = header_offset + 30 + name_length + extra_length
            if data_offset % PAGE_16KB != 0:
                raise ValueError(
                    f"{name}: dados do .so no offset {data_offset}, nao alinhados a {PAGE_16KB}"
                )
            print(
                f"OK {name}: {len(data)} bytes, {loads} segmentos PT_LOAD, "
                f"p_align minimo={min_align}, offset no APK={data_offset}"
            )


def main():
    if len(sys.argv) != 2:
        print("Uso: verificar_alinhamento_16kb.py caminho/do/app.apk", file=sys.stderr)
        return 2
    try:
        verify_apk(sys.argv[1])
    except (OSError, zipfile.BadZipFile, ValueError) as error:
        print(f"FALHA: {error}", file=sys.stderr)
        return 1
    print("Alinhamento de 16 KB verificado com sucesso.")
    return 0


if __name__ == "__main__":
    sys.exit(main())

from pathlib import Path
from collections import defaultdict
from openpyxl import load_workbook
import csv
import re
import sys

# Pasta que contém as pastas 0000, 0001, 0432(surtr) etc.
PASTA_ALVO = Path(r"C:\Users\Zel\Downloads\Persona\MODEL\output")

# O Excel será selecionado ao iniciar o script.
PADRAO_PASTA = re.compile(r"^(\d{4})")


def texto_id(valor):
    """Converte o ID do Excel para quatro dígitos, preservando zeros à esquerda."""
    if valor is None:
        return None
    s = str(valor).strip()
    if not s:
        return None
    # Trata valores numéricos que o Excel eventualmente tenha salvo como 432.0.
    if re.fullmatch(r"\d+\.0", s):
        s = s[:-2]
    if s.isdigit():
        return s.zfill(4)
    return s


def escolher_excel():
    try:
        import tkinter as tk
        from tkinter import filedialog
        root = tk.Tk()
        root.withdraw()
        root.attributes("-topmost", True)
        arquivo = filedialog.askopenfilename(
            title="Selecione a planilha de IDs e nomes",
            filetypes=[("Planilhas Excel", "*.xlsx *.xlsm"), ("Todos os arquivos", "*.*")]
        )
        root.destroy()
        return Path(arquivo) if arquivo else None
    except Exception:
        caminho = input("Caminho completo do arquivo Excel: ").strip().strip('"')
        return Path(caminho) if caminho else None


def main():
    print("=== Renomeador de pastas Persona 5 ===")
    print(f"Pasta-alvo: {PASTA_ALVO}")

    if not PASTA_ALVO.is_dir():
        print("ERRO: a pasta-alvo não existe. Confira o caminho no início do script.")
        input("Pressione Enter para sair...")
        return

    excel = escolher_excel()
    if not excel or not excel.is_file():
        print("Nenhum arquivo Excel válido foi selecionado. Nada foi alterado.")
        return

    try:
        wb = load_workbook(excel, read_only=True, data_only=True)
    except Exception as e:
        print(f"Não foi possível abrir o Excel: {e}")
        return

    # Procura a planilha e as colunas pelos cabeçalhos, sem depender da posição delas.
    ws = next((s for s in wb.worksheets if "Lista Completa" in s.title), wb.worksheets[0])
    linhas = ws.iter_rows(values_only=True)
    cabecalho = next(linhas, None)
    if not cabecalho:
        print("A planilha está vazia.")
        return

    cabecalhos = {str(v).strip().casefold(): i for i, v in enumerate(cabecalho) if v is not None}
    if "id decimal" not in cabecalhos or "nome" not in cabecalhos:
        print("Não encontrei as colunas 'ID Decimal' e 'Nome' na primeira linha da planilha.")
        return

    idx_id = cabecalhos["id decimal"]
    idx_nome = cabecalhos["nome"]
    mapa = {}
    for linha in linhas:
        if len(linha) <= max(idx_id, idx_nome):
            continue
        id_dec = texto_id(linha[idx_id])
        nome = str(linha[idx_nome]).strip() if linha[idx_nome] is not None else ""
        if id_dec and nome:
            mapa[id_dec] = nome

    # Considera somente os quatro primeiros dígitos de qualquer pasta que comece com um ID,
    # ignorando todo o restante do nome: 0461, 0461(Izanagi no Okaami), 0461 - antigo etc.
    encontradas = []
    for pasta in PASTA_ALVO.iterdir():
        if not pasta.is_dir():
            continue
        m = PADRAO_PASTA.match(pasta.name)
        if m and m.group(1) in mapa:
            novo_nome = mapa[m.group(1)]
            if pasta.name != novo_nome:
                encontradas.append((pasta, novo_nome, m.group(1)))

    # Nomes repetidos no Excel podem fazer duas pastas quererem o mesmo destino.
    por_destino = defaultdict(list)
    for pasta, novo_nome, id_dec in encontradas:
        por_destino[novo_nome.casefold()].append((pasta, novo_nome, id_dec))

    plano = []
    ignoradas = []
    for pasta, novo_nome, id_dec in encontradas:
        motivo = None
        if len(por_destino[novo_nome.casefold()]) > 1:
            motivo = "nome de destino repetido no Excel"
        else:
            destino = PASTA_ALVO / novo_nome
            if destino.exists() and destino != pasta:
                motivo = "já existe uma pasta/arquivo com esse nome"
        if motivo:
            ignoradas.append((pasta.name, novo_nome, id_dec, motivo))
        else:
            plano.append((pasta, PASTA_ALVO / novo_nome, id_dec))

    print(f"\nPastas encontradas para renomear: {len(encontradas)}")
    print(f"Renomeações sem conflito: {len(plano)}")
    print(f"Ignoradas por conflito: {len(ignoradas)}")
    print("\nPrévia das primeiras 30 alterações:")
    for origem, destino, id_dec in plano[:30]:
        print(f"  {origem.name}  ->  {destino.name}")
    if len(plano) > 30:
        print(f"  ... e mais {len(plano) - 30} pastas")

    if ignoradas:
        print("\nConflitos que serão deixados para ajuste manual:")
        for antigo, novo, id_dec, motivo in ignoradas:
            print(f"  ID {id_dec}: {antigo} -> {novo} ({motivo})")

    if not plano:
        print("\nNenhuma pasta pode ser renomeada com segurança.")
    else:
        resposta = input("\nDigite RENOMEAR para executar as alterações (qualquer outra coisa cancela): ").strip()
        if resposta == "RENOMEAR":
            sucesso = 0
            erros = []
            for origem, destino, id_dec in plano:
                try:
                    origem.rename(destino)
                    sucesso += 1
                except Exception as e:
                    erros.append((origem.name, destino.name, str(e)))
            print(f"\nConcluído: {sucesso} pasta(s) renomeada(s).")
            for antigo, novo, erro in erros:
                print(f"ERRO: {antigo} -> {novo}: {erro}")
        else:
            print("\nCancelado. Nenhuma pasta foi alterada.")

    # Salva relatório ao lado da pasta output.
    relatorio = PASTA_ALVO.parent / "relatorio_renomeacao_personas.csv"
    try:
        with relatorio.open("w", newline="", encoding="utf-8-sig") as f:
            w = csv.writer(f, delimiter=";")
            w.writerow(["ID Decimal", "Nome atual", "Nome desejado", "Status/Motivo"])
            for origem, destino, id_dec in plano:
                w.writerow([id_dec, origem.name, destino.name, "Incluída no plano; confira a execução no terminal"])
            for antigo, novo, id_dec, motivo in ignoradas:
                w.writerow([id_dec, antigo, novo, motivo])
        print(f"Relatório salvo em: {relatorio}")
    except Exception as e:
        print(f"Não foi possível salvar o relatório: {e}")

    input("\nPressione Enter para fechar...")


if __name__ == "__main__":
    main()

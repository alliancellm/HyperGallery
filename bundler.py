# -*- coding: utf-8 -*-
import os

def bundle_project(output_file="project_context.txt"):
    # Atlanacak dizinler (Hafızayı şişirmemek için)
    ignore_list = ['__pycache__', '.git', 'venv', '.venv','Logs', 'bin', 'obj']
    
    with open(output_file, "w", encoding="utf-8") as master:
        master.write("=== PROJE ANATOMİSİ VE DOSYA AĞACI ===\n\n")
        
        for root, dirs, files in os.walk("."):
            # Gereksiz dizinleri filtrele
            dirs[:] = [d for d in dirs if d not in ignore_list]
            
            level = root.replace(".", "").count(os.sep)
            indent = " " * 4 * level
            master.write(f"{indent}[DIR] {os.path.basename(root)}/\n")
            
            sub_indent = " " * 4 * (level + 1)
            for f in files:
                if f.endswith(('.php', '.sql')) and f != "project_context.txt":
                    master.write(f"{sub_indent}[FILE] {f}\n")
                    
                    # Dosya içeriğini oku ve ekle
                    file_path = os.path.join(root, f)
                    try:
                        with open(file_path, "r", encoding="utf-8") as code_file:
                            content = code_file.read()
                            master.write(f"\n{sub_indent}--- CONTENT START: {f} ---\n")
                            master.write(content)
                            master.write(f"\n{sub_indent}--- CONTENT END: {f} ---\n\n")
                    except Exception as e:
                        master.write(f"{sub_indent}[!] Okuma Hatası: {e}\n")

    print(f"--- Proje birleştirildi: {output_file} ---")

if __name__ == "__main__":
    bundle_project()

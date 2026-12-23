# BITTASecurity 0.3.0 (Android 11 ou mais novo)

Este ZIP é o código do aplicativo. Falta gerar o APK (passo abaixo).

## O que mudou na 0.3.0
- **Entrada com usuário, senha e licença** (BS-XXXX-XXXX-XXXX), conferida no site. É só na primeira vez. A senha não fica no celular; o acesso fica cifrado no cofre do Android.
- **IA online** pelo site e pela Ponte da IA. Sem internet, sem licença ativa ou com a IA desligada, responde o guia do celular.
- **Achar repetidos:** compara o conteúdo inteiro, apaga vários de uma vez e nunca deixa apagar todas as cópias.
- **Guia do celular** com 30 temas (golpes, Pix, WhatsApp clonado, celular roubado e outros) e que entende erro de digitação.
- Diagnóstico vai para o Painel, BITTASecurity, só quando o cliente confirma.
- Saíram: campos de servidor e modelo e o envio de foto (a IA online só lê texto).
- O botão BITTARELLO TV abre o site oficial.
- Logo oficial. A chave de assinatura de teste saiu do projeto.

Precisa do site na versão 7.4 publicado. O endereço está em `Conta.java`, na linha `SITE`.

## Gerar o APK
**No Android Studio (mais fácil):** abra esta pasta, espere sincronizar e use Build, Generate Signed App Bundle or APK, APK. Em Key store path, escolha Create new na primeira vez e guarde o arquivo **fora** desta pasta.

**No Linux ou WSL:** com Android SDK 35 e JDK, rode `ANDROID_HOME=/caminho/sdk bash tools/build-apk.sh`.

## A chave de assinatura
- É ela que prova que a atualização é sua. **Perdeu a chave ou a senha, não atualiza mais o aplicativo dos clientes.**
- Guarde duas cópias (por exemplo, um pen drive e um cofre de senhas). Não mande para ninguém nem para uma IA.
- A 0.2.0 usava outra chave: desinstale a versão antiga antes de instalar esta.

## Testar em um celular antes de vender
Entrar; senha errada; sem internet; escanear e cancelar; achar repetidos com arquivos de teste; excluir; perguntar com a IA ligada e desligada; falar em vez de digitar; desconectar pelo site; sair.

## Conferido até agora
- Código compilado para conferência com as bibliotecas do Android, sem gerar APK. Não foi executado em celular nem em emulador.
- `tests/SmokeTest.java`: 38 verificações do guia, dos sinais de risco e dos repetidos.

## Limites
Não é antivírus e não garante celular sem vírus. Não lê conversas, senhas nem dados internos de outros aplicativos. Para publicar na Play Store, o acesso a todos os arquivos precisa de aprovação do Google.

1 - O endereço do servidor (localhost, IP, grupo multicast) está escrito diretamente no código do cliente? Isso favorece ou prejudica a transparência de localização?

TCP - Esta escrito no codigo e sim prejudica a trasparencia pois o cliente tem que escrever diretamente a porta de comunicacao
UDP - Esta escrito no codigo e sim prejudica a trasparencia pois o cliente tem que escrever diretamente a porta de comunicacao
MultiCast - Esta escrito no codigo e sim prejudica a trasparencia pois o cliente tem que escrever diretamente a porta de comunicacao
WebSocket - Esta escrito no codigo e sim prejudica a trasparencia pois o cliente tem que escrever diretamente a porta de comunicacao

2 - Para “perguntar uma coisa” ao servidor, o cliente precisa montar uma string de texto manualmente (e o servidor precisa interpretá-la/fazer parsing)? Isso é meio-termo, presença ou ausência de transparência de acesso?

TCP - Sim ele faz essa montagem de uma string e parsing e sim isso é uma ausência de transparência de acesso
UDP - Sim ele faz essa montagem de uma string e parsing e sim isso é uma ausência de transparência de acesso
MultiCast - Sim ele faz essa montagem de uma string e parsing e sim isso é uma ausência de transparência de acesso
WebSocket - Sim ele faz essa montagem de uma string e parsing e sim isso é uma ausência de transparência de acesso

3 - O que aconteceria com o cliente se o servidor mudasse de máquina amanhã? Alguma dessas quatro soluções sobreviveria a essa mudança sem alterar o código-fonte do cliente?

TCP - s
UDP -
MultiCast -
WebSocket - 
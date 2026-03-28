# Project Report

- Author: Lucian Urîtu
- Email: l.uritu@student.maastrichtuniversity.nl
- Student ID number: i6380834

## Gemini Lite Client Program

Gemini Lite Client sends requests using the Gemini-Lite protocol and prints the received documents. The main functionality is implemented in Client.java, using helper classes: Request.java; Reply.java; Engine.java.

### Run (being in the root of the repository):
1) After building the jar file using:

        mvn clean package
2) java -cp target/bcs2110.jar gemini_lite.Client {URI}
   
        Example: java -cp target/bcs2110.jar gemini_lite.Client gemini-lite://demo.svc.leastfixedpoint.nl/

### Program Behaviour:
- The client accepts one URI argument.
- It opens a TCP connection to the specified host. If no port was given, if defaults to 1958
- The response is then handled by the Engine class.

### Engine Response Handling:
- Class 1 (Input): prompts are handled and forwarded if needed.
- Class 2 (Success): response body is streamed.
- Class 3 (Redirect): redirects are directed and reported to the user. 
- Class 4 and 5 (Errors): diagnostic messages are printed to stderr.

### Exit codes:
- 0 -> Success
- 1 -> Error
- 2 -> Redirect detected

## Gemini Lite Server Program

Gemini Lite Server Program is a minimal Gemini-lite file server that accepts plain TCP connections and servers files from a configured document root.
### Run (being in the root of the repository):
1) After building the jar file using:
        mvn clean package
2) java -cp target/bcs2110.jar gemini_lite.Server {directory) (port)
   
        Example: java -cp target/bcs2110-2025.jar gemini_lite.Server /tmp/docroot
    (If the user doesn't specify the port, the server will start on default gemini-lite port 1958)
### Program Behaviour
- Reads one CRLF -terminated request line per TCP connection 
- Maps the URI to a file under the document root
- Returns a 20 <media-type> reply with the file body on success.
- Prevents directory traversal by checking canonical paths.

## Gemini Lite Proxy Program
A Gemini-Lite proxy that accepts local client requests, acts as a client to the remote Gemini server, and forwards replies back to the local client.

### Run (being in the root of the repository)
1) After building the jar file using:
        mvn clean package
2) java -cp target/bcs2110.jar gemini_lite.Server (port)
   
        Example: java -cp target/bcs2110-2025.jar gemini_lite.Server 2005

### Program Behaviour
- Listens on the given TCP port and accepts one request per connection.
- For each incoming requests the proxy uses ProxyRequestHandle to connect to the remote host in the requested URI, and forward the remote server's status and body back to the client.
- Redirects (class 3) and success bodies (class 2) are followed/forwared by the proxy.
- Input (class 1) are relayed, meaning that the proxy forwards the server prompt to the client and forwards the client's response back to the remote server.
- Slowdown / temporary failure replies are handled by the ProxyRequestHandle in the same way the client logic does.

## Alternative DNS, Bakeoff and Wireshark outputs

### Lab 4:
- Step 1:
    - Modified /etc/bind/named.conf.local:

            zone "boogle.lab-kale" {
                type primary;
                file "/var/lib/bind/db.zone.lab-kale";
            };

    - Modified modified /var/lib/bind/db.zone.lab-kal:

            - ```
            $TTL    10
            @       IN      SOA     ns1.boogle.lab-kale. hostmaster.boogle.lab-kale. (
                                        1         ; Serial
                                        10         ; Refresh
                                        10         ; Retry
                                        10         ; Expire
                                        10 )       ; Negative Cache TTL
            ;
            @       IN      NS      ns1.boogle.lab-kale.
            ; change 1.2.3.4 to ip address of pi
            ns1     IN      A       10.2.0.108

            ; sub.zone.lab-kale. IN NS ns1.sub.zone.lab-kale.
            ; ns1.sub.zone.lab-kale. IN A 1.2.3.4
            gemini.boogle.lab-kale. IN A 10.2.0.108
            hello.boogle.lab-kale. IN TXT "Hello World!"
            omar.boogle.lab-kale. IN A 10.2.1.254
            lucian.boogle.lab-kale. IN A 10.2.1.156
            ns1.carbonara.boogle.lab-kale. IN A 10.2.0.126
            carbonara.boogle.lab-kale. IN NS ns1.carbonara.boogle.lab-kale.
            ns1.boogeyman.boogle.lab-kale. IN A 10.2.0.101
            boogeyman.boogle.lab-kale. IN NS ns1.boogeyman.boogle.lab-kale.
            ns1.george.boogle.lab-kale. IN A 10.2.0.106
            george.boogle.lab-kale. IN NS ns1.george.boogle.lab-kale.
            ns1.kyle.boogle.lab-kale. IN A 10.2.0.123
            kyle.boogle.lab-kale. IN NS ns1.kyle.boogle.lab-kale.
            ns1.gagauziya.boogle.lab-kale. IN A 10.2.0.118
            gagauziya.boogle.lab-kale. IN NS ns1.gagauziya.boogle.lab-kale.
            ns1.tfdns.boogle.lab-kale. IN A 10.2.0.121
            tfdns.boogle.lab-kale. IN NS ns1.tfdns.boogle.lab-kale.
            ns1.vlad.boogle.lab-kale. IN A 10.2.0.141
            vlad.boogle.lab-kale IN NS ns1.vlad.boogle.lab-kale
- Step 2(Trace):

        pi0044@pi0044:~ $ dig -t ns lab-kale

        ; <<>> DiG 9.18.41-1~deb12u1-Debian <<>> -t ns lab-kale
        ;; global options: +cmd
        ;; Got answer:
        ;; ->>HEADER<<- opcode: QUERY, status: NOERROR, id: 11509
        ;; flags: qr rd ra; QUERY: 1, ANSWER: 1, AUTHORITY: 0, ADDITIONAL: 2

        ;; OPT PSEUDOSECTION:
        ; EDNS: version: 0, flags:; udp: 1232
        ; COOKIE: 1384b4a62732109e01000000691ef749cdd1f5b066d270e1 (good)
        ;; QUESTION SECTION:
        ;lab-kale.                      IN      NS

        ;; ANSWER SECTION:
        lab-kale.               10      IN      NS      ns1.lab-kale.

        ;; ADDITIONAL SECTION:
        ns1.lab-kale.           10      IN      A       10.2.0.100

        ;; Query time: 75 msec
        ;; SERVER: 10.2.0.1#53(10.2.0.1) (UDP)
        ;; WHEN: Thu Nov 20 12:11:05 CET 2025
        ;; MSG SIZE  rcvd: 99
    ____________________________________________________________________________________________
        pi0044@pi0044:~ $ dig @10.2.0.100 boogle.lab-kale

        ; <<>> DiG 9.18.41-1~deb12u1-Debian <<>> @10.2.0.100 boogle.lab-kale
        ; (1 server found)
        ;; global options: +cmd
        ;; Got answer:
        ;; ->>HEADER<<- opcode: QUERY, status: NOERROR, id: 5528
        ;; flags: qr rd; QUERY: 1, ANSWER: 0, AUTHORITY: 1, ADDITIONAL: 2
        ;; WARNING: recursion requested but not available

        ;; OPT PSEUDOSECTION:
        ; EDNS: version: 0, flags:; udp: 1232
        ; COOKIE: 3ad84b1632d8acc201000000691ef80bef55f921527e372d (good)
        ;; QUESTION SECTION:
        ;boogle.lab-kale.               IN      A

        ;; AUTHORITY SECTION:
        boogle.lab-kale.        10      IN      NS      ns1.boogle.lab-kale.

        ;; ADDITIONAL SECTION:
        ns1.boogle.lab-kale.    10      IN      A       10.2.0.108

        ;; Query time: 811 msec
        ;; SERVER: 10.2.0.100#53(10.2.0.100) (UDP)
        ;; WHEN: Thu Nov 20 12:14:19 CET 2025
        ;; MSG SIZE  rcvd: 106
    ____________________________________________________________________________________________
        dig @ns1.boogle.lab-kale carbonara.boogle.lab-kale

        ; <<>> DiG 9.18.41-1~deb12u1-Debian <<>> @ns1.boogle.lab-kale carbonara.boogle.lab-kale
        ; (1 server found)
        ;; global options: +cmd
        ;; Got answer:
        ;; ->>HEADER<<- opcode: QUERY, status: NOERROR, id: 18181
        ;; flags: qr rd; QUERY: 1, ANSWER: 0, AUTHORITY: 1, ADDITIONAL: 2
        ;; WARNING: recursion requested but not available

        ;; OPT PSEUDOSECTION:
        ; EDNS: version: 0, flags:; udp: 1232
        ; COOKIE: f3221827c89a9c6d01000000691ef84cee65547c949aca21 (good)
        ;; QUESTION SECTION:
        ;carbonara.boogle.lab-kale.     IN      A

        ;; AUTHORITY SECTION:
        carbonara.boogle.lab-kale. 10   IN      NS      ns1.carbonara.boogle.lab-kale.

        ;; ADDITIONAL SECTION:
        ns1.carbonara.boogle.lab-kale. 10 IN    A       10.2.0.126

        ;; Query time: 0 msec
        ;; SERVER: 10.2.0.108#53(ns1.boogle.lab-kale) (UDP)
        ;; WHEN: Thu Nov 20 12:15:24 CET 2025
        ;; MSG SIZE  rcvd: 116

- Step 3:
    - My index.gmi:

            \# Welcome to Lucian's Boogle Gemini Server
            => /hello.gmi Hello World
            => /test.txt .txt document
            => /sea.jpg beautiful sea
- Step 4:
    - index.gmi that I retrieved:

                java -cp target/lucian.jar gemini_lite.Client gemini-lite://efren.transnistria.moldova.lab-kale:1958/index.gmi
                \# Welcome to the Transnistria Gemini Server
                Hello!
                This is the Gemini server for transnistria.moldova.lab-kale.

                => hello.gmi Say hello
                => about.gmi About this server

                Thank you for visiting!
                -andrew and efren

### Lab 5: Packet capture of joining a network

1) What are the source and destination ethernet addresses for the request packet?

        - Source Ethernet Address: 92:5f:63:a8:c0:d7
        - Destination Ethernet Address: ff:ff:ff:ff:ff:ff

2) What are the IP source and destination addresses in the request packet?

        - IP source address: 0.0.0.0 (no IP address yet)
        - IP destination address: 255.255.255.255 (all hosts on the network)

3) What are the UDP source and destination port numbers in the request packet?

        - UDP source port: 68
        - UDP destination port: 67

4) What is the value of the DHCP “Your (client) IP address” field in the request packet?
        
        - My (client) IP address: 0.0.0.0

5) Does the request contain an Option 50 (Requested IP Address)? If so, what is the IP address being requested?
        
        - Yes, IP address being requested: 10.2.1.240

6) What are the source and destination ethernet addresses for the ACK packet?

        - Source ethernet address: 2c:cf:67:32:7f:67
        - Destination ethernet address: 30:03:c8:37:7e:d5

7) What are the IP source and destination addresses in the ACK packet?

        - IP source address: 10.2.0.1
        - IP destination address: 10.2.1.156

8) What are the UDP source and destination port numbers in the ACK packet?

        - UDP source port number: 67
        - UDP destination port number: 68

9) What is the value of the DHCP “Your (client) IP address” field in the ACK packet?

        - My (client) IP address: 10.2.1.156

10) What are the values of the following DHCP options in the ACK packet?

        - Option (1) Subnet Mask: 255.255.252.0
        - Option (3) Router: 10.2.0.3
        - Option (6) Domain Name Server: 10.2.0.1

11) Look back at Lab 2. Use the appropriate command (ip route, netstat -rn, or route print) to print out your laptop’s forwarding table. Satisfy yourself you can find the Subnet Mask and Router from the DHCP ACK packet in your machine’s forwarding table. Copy and paste the table into your report

- To get my laptop's IPv4 forwarding table, I used the netstat -rn command.

        IPv4 Route Table
        ===========================================================================
        Active Routes:
        Network Destination        Netmask          Gateway       Interface  Metric
                0.0.0.0          0.0.0.0      145.127.0.1   145.127.71.180     35
                127.0.0.0        255.0.0.0         On-link         127.0.0.1    331
                127.0.0.1  255.255.255.255         On-link         127.0.0.1    331
        127.255.255.255  255.255.255.255         On-link         127.0.0.1    331
        145.127.0.0    255.255.128.0         On-link    145.127.71.180    291
        145.127.71.180  255.255.255.255         On-link    145.127.71.180    291
        145.127.127.255  255.255.255.255         On-link    145.127.71.180    291
        172.31.192.0    255.255.240.0         On-link      172.31.192.1   5256
        172.31.192.1  255.255.255.255         On-link      172.31.192.1   5256
        172.31.207.255  255.255.255.255         On-link      172.31.192.1   5256
        192.168.56.0    255.255.255.0         On-link      192.168.56.1    281
        192.168.56.1  255.255.255.255         On-link      192.168.56.1    281
        192.168.56.255  255.255.255.255         On-link      192.168.56.1    281
        192.168.112.0    255.255.240.0         On-link     192.168.112.1   5256
        192.168.112.1  255.255.255.255         On-link     192.168.112.1   5256
        192.168.127.255  255.255.255.255         On-link     192.168.112.1   5256
                224.0.0.0        240.0.0.0         On-link         127.0.0.1    331
                224.0.0.0        240.0.0.0         On-link      192.168.56.1    281
                224.0.0.0        240.0.0.0         On-link    145.127.71.180    291
                224.0.0.0        240.0.0.0         On-link      172.31.192.1   5256
                224.0.0.0        240.0.0.0         On-link     192.168.112.1   5256
        255.255.255.255  255.255.255.255         On-link         127.0.0.1    331
        255.255.255.255  255.255.255.255         On-link      192.168.56.1    281
        255.255.255.255  255.255.255.255         On-link    145.127.71.180    291
        255.255.255.255  255.255.255.255         On-link      172.31.192.1   5256
        255.255.255.255  255.255.255.255         On-link     192.168.112.1   5256
        ===========================================================================


## Reflection on Gemini Lite

1) Compare and contrast Gemini Lite’s response codes with HTTP/1.1’s response codes. Why do you think the designer of Gemini chose to depart from the classification scheme used by HTTP?

When compared to HTTP/1.1, Gemini Lite's response codes are significantly more straightforward. Gemini Lite only uses a small set of 2 digits codes grouped in categories such as: input, success, etc, but HTTP uses five boards classes of codes with many specific meanings. For instance, HTTP separates "404 Not Found", "500 Internal Server Error", "403 Forbidden", but in Gemini Lite these would be a small group of error codes without distinctions. The people that designed Gemini most probably chose this implementation because they wanted to keep the protocol minimal and easier to implement, while avoiding ambiguous information, making it more lightweight, compared with HTTP.

2) Suggest some reasons why implementing a caching proxy is challenging (or even impossible!) given the Gemini Lite specification as it stands. Caching differs from archival (see “bonus enhancements” section for the Proxy program): archival only sends its local copy of a resource if the upstream server is unavailable, while caching uses the local copy (if it is “fresh” enough) even if the upstream server is available.

Implementing a caching proxy would be difficult for Gemini Lite because the documentation doesn't provide any information on this topic. In a response, we don't have any timestamps, "Expiring", "Last modified", and other metrics that would be required to implement this feature. Also, the protocol doesn't give the proxy any information about whether something was changed or not. Because of this, a proxy has no way to know if its stored copy is still correct or no, making proper caching basically impossible with the current specification of Gemini Lite.

3) Is it acceptable, within the specification, for a proxy to simply relay redirections and “slow down” responses that it receives from upstream? Why or why not? Which position should the specification take on this question, in your opinion, and why?

Yes, it is acceptable, within the specification, for a proxy to relay redirections and slow down responses, because the specification says that a proxy is treated as a normal Client. This means that a proxy is not required to change or filter the responses he receives. I believe that this is a good implementation of proxy because it keeps it simple and easy to implement. They should pass information through without changing the behaviour of server, so users could get the same information as if they were connected directed with server.

4) Imagine you are building a graphical browser for Gemtext, with clickable hyperlinks and so on. Imagine you are asked to change the overall system—this could mean any combination of changes to your client program, to gemini-lite servers, or to the gemini-lite or Gemtext protocol specifications themselves—to implement support for inline display of images in a page.

- Do you need to make changes to the gemini-lite network protocol? If so, which?

I would say no. The protocol already lets a server send any MIME type, so we can already send image/png or image/jpeg. We don't need something special, still just request URL and response with MIME type and data.

- Do you need to make changes to the Gemtext format? If so, which?

Probably yes. For example, if user want a clear way to show images, we can change the rules for Gemtext such that, a line "=>cat.png Picture of cat" could tell graphical browser to display the image right in the page, with the text: "Picture of cat", leaving the text only clients treat it as a normal link.

- Do you need to change the specification for how clients are required to behave? If so, how? Perhaps there’s an alternative interaction style that allows inline display of images while sticking to the letter of the spec?

Yes. Right now, Gemini clients only have to open a link when the user clicks it. The rules to display images on page can be updated such that, a graphical client is allowed to load images links automatically and show the image directly, without the user clicking it. Text only clients can just ignore this and show the links as before, and we don't break everything with this change.

5) Criticise the protocol more generally, in light of the needs of application programs as discussed in class. Does it offer reliable delivery? Does it make efficient use of available bandwidth? Is it precisely-enough specified? How could it be improved?

Gemini Lite protocol is very simple, this creating problems for real application programs. It is a reliable delivery because uses TCP, so messages are sent reliably and in order, but it doesn't add any other reliability except TCP. However, because it opens a new TLS for every connection, it makes it very slow and doesn't use bandwidth efficiently, making its performance worse. Also, there is no support for caching, or reusing components, so the protocol can be slower and less efficient. When it comes to its precision, it isn't precisesly enough because many behaviours are left undefined. The protocol doesn't say how clients should handle unusual cases, like unexpected MIME types, missing metadata, and others. This can lead to different implementation, meaning clients behaving differently in the same situations, making hard to build more advanced application programs.

It can defently be improved by defining clearer rules for error handling, adding caching information, and allowing client to reuse the connection to make it faster. All this changes would help creating complex application programs and make the protocol more useful in practice, while also keeping a simple design. 
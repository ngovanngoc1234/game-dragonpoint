package longtinh.login;

/**
 * Giao dien chung cho trang quan tri (http://127.0.0.1:999/admin) va trang nap diem.
 * CSP cua trang chi cho phep CSS inline, khong script/anh ngoai -> icon ve bang SVG inline.
 */
final class AdminTheme {
    private AdminTheme() { }

    static final String CSS =
        ":root{--bg:#0b1019;--bg2:#111827;--panel:#151d2c;--panel2:#1b2538;--line:#26324a;--line2:#33415e;"
        + "--text:#e7ecf5;--muted:#8d99b0;--gold:#e5b759;--gold2:#f6d58b;--jade:#36c39a;--blue:#5d8ff0;"
        + "--red:#e35d5d;--amber:#f0a73c;--radius:14px;--shadow:0 10px 30px rgba(0,0,0,.35)}"
        + "*{box-sizing:border-box}html,body{margin:0;min-height:100%}"
        + "body{font:14.5px/1.55 'Segoe UI',Roboto,'Helvetica Neue',Arial,sans-serif;color:var(--text);"
        + "background:radial-gradient(1200px 600px at 85% -10%,rgba(229,183,89,.10),transparent 60%),"
        + "radial-gradient(900px 500px at -10% 110%,rgba(54,195,154,.08),transparent 60%),var(--bg)}"
        + "a{color:var(--gold2);text-decoration:none}a:hover{text-decoration:underline}"
        + "h1,h2,h3{font-weight:650;letter-spacing:.2px;margin:0}"
        + "h2{font-size:19px;margin:26px 0 12px;display:flex;align-items:center;gap:10px}"
        + "h2:before{content:'';width:4px;height:18px;border-radius:2px;background:linear-gradient(var(--gold2),var(--gold))}"
        + "h3{font-size:15.5px;margin:22px 0 10px;color:var(--gold2)}"
        + "p{margin:10px 0}small{color:var(--muted)}code{font:13px Consolas,monospace;background:#0d1422;border:1px solid var(--line);"
        + "padding:1px 6px;border-radius:6px;color:var(--gold2)}"
        // khung trang
        + ".shell{display:grid;grid-template-columns:248px 1fr;min-height:100vh}"
        + ".side{position:sticky;top:0;height:100vh;overflow:auto;background:linear-gradient(180deg,#121a2a,#0d1320);"
        + "border-right:1px solid var(--line);padding:20px 14px;display:flex;flex-direction:column;gap:6px}"
        + ".brand{display:flex;align-items:center;gap:12px;padding:4px 8px 18px;border-bottom:1px solid var(--line);margin-bottom:10px}"
        + ".brand svg{flex:none}.brand b{display:block;font:700 18px Georgia,'Times New Roman',serif;letter-spacing:1px;"
        + "background:linear-gradient(90deg,var(--gold2),var(--gold));-webkit-background-clip:text;background-clip:text;color:transparent}"
        + ".brand span{font-size:12px;color:var(--muted)}"
        + ".side a.nav{display:flex;align-items:center;gap:11px;padding:9px 12px;border-radius:10px;color:#c3cbdb;"
        + "font-weight:500;border:1px solid transparent;transition:background .15s,color .15s}"
        + ".side a.nav svg{opacity:.75}.side a.nav:hover{background:#18223a;color:#fff;text-decoration:none}"
        + ".side a.nav.on{background:linear-gradient(90deg,rgba(229,183,89,.18),rgba(229,183,89,.04));"
        + "border-color:rgba(229,183,89,.35);color:var(--gold2)}.side a.nav.on svg{opacity:1}"
        + ".side .foot{margin-top:auto;padding:14px 8px 0;border-top:1px solid var(--line);font-size:12px;color:var(--muted)}"
        + ".content{min-width:0;display:flex;flex-direction:column}"
        + ".top{display:flex;align-items:center;gap:14px;padding:16px 30px;border-bottom:1px solid var(--line);"
        + "background:rgba(11,16,25,.75);backdrop-filter:blur(8px);position:sticky;top:0;z-index:5}"
        + ".top h1{font-size:20px;flex:1}.top form{margin:0;padding:0;border:0;background:none;box-shadow:none}"
        + ".top form button{margin:0}"
        + "main{padding:6px 30px 40px;max-width:1240px;width:100%}"
        // the trang thai
        + ".pill{display:inline-flex;align-items:center;gap:7px;padding:5px 12px;border-radius:999px;font-size:12.5px;"
        + "font-weight:600;border:1px solid var(--line2);background:var(--panel)}"
        + ".pill i{width:8px;height:8px;border-radius:50%;background:var(--muted)}"
        + ".pill.ok{color:#7be0c0;border-color:rgba(54,195,154,.45)}.pill.ok i{background:var(--jade);box-shadow:0 0 8px var(--jade)}"
        + ".pill.bad{color:#f39a9a;border-color:rgba(227,93,93,.45)}.pill.bad i{background:var(--red)}"
        + ".badge{display:inline-block;padding:2px 9px;border-radius:999px;font-size:12px;font-weight:600;"
        + "background:#22304a;color:#b9c6de;white-space:nowrap}"
        + ".badge.ok{background:rgba(54,195,154,.15);color:#6fe0bd}.badge.bad{background:rgba(227,93,93,.16);color:#f39a9a}"
        + ".badge.gold{background:rgba(229,183,89,.16);color:var(--gold2)}.badge.blue{background:rgba(93,143,240,.16);color:#a7c3ff}"
        // the so lieu
        + "section.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:16px;margin:22px 0 6px}"
        + ".card{position:relative;overflow:hidden;background:linear-gradient(160deg,var(--panel2),var(--panel));"
        + "border:1px solid var(--line);border-radius:var(--radius);padding:18px 18px 16px;box-shadow:var(--shadow);color:var(--muted);font-size:13px}"
        + ".card .ic{width:40px;height:40px;border-radius:12px;display:grid;place-items:center;margin-bottom:12px;"
        + "background:rgba(229,183,89,.14);color:var(--gold2)}"
        + ".card.jade .ic{background:rgba(54,195,154,.14);color:#6fe0bd}.card.blue .ic{background:rgba(93,143,240,.15);color:#a7c3ff}"
        + ".card.red .ic{background:rgba(227,93,93,.15);color:#f39a9a}"
        + ".card strong{display:block;font-size:26px;line-height:1.2;color:var(--text);margin-top:4px;font-weight:700}"
        + ".card:after{content:'';position:absolute;right:-30px;top:-30px;width:110px;height:110px;border-radius:50%;"
        + "background:radial-gradient(rgba(255,255,255,.06),transparent 70%)}"
        // khung noi dung, form
        + "form,.details,.panel{background:linear-gradient(170deg,var(--panel2),var(--panel));border:1px solid var(--line);"
        + "border-radius:var(--radius);padding:18px 20px;margin:14px 0;box-shadow:var(--shadow)}"
        + "label{display:block;font-weight:600;font-size:13px;color:#c3cbdb;margin:14px 0 6px}"
        + "form>label:first-of-type,form>input[type=hidden]+label{margin-top:2px}"
        + "input,select{font:inherit;color:var(--text);background:#0d1422;border:1px solid var(--line2);border-radius:10px;"
        + "padding:9px 12px;max-width:100%;outline:none;transition:border-color .15s,box-shadow .15s}"
        + "input:not([type=checkbox]),select{width:100%}"
        + "input:focus,select:focus{border-color:var(--gold);box-shadow:0 0 0 3px rgba(229,183,89,.18)}"
        + "input[type=checkbox]{width:18px;height:18px;accent-color:var(--gold);vertical-align:-3px;margin:0 8px 0 0}"
        + "label.check{display:flex;align-items:center;font-weight:500;padding:9px 12px;border:1px solid var(--line);"
        + "border-radius:10px;background:#0f1726;margin:8px 0;cursor:pointer}"
        + "button,.button{display:inline-flex;align-items:center;gap:8px;font:600 13.5px/1 inherit;font-family:inherit;cursor:pointer;"
        + "padding:10px 16px;margin-top:14px;border-radius:10px;border:1px solid rgba(229,183,89,.6);color:#1a1405;"
        + "background:linear-gradient(180deg,var(--gold2),var(--gold));box-shadow:0 4px 14px rgba(229,183,89,.22);"
        + "text-decoration:none;transition:transform .08s,filter .15s}"
        + "button:hover,.button:hover{filter:brightness(1.07);text-decoration:none}button:active{transform:translateY(1px)}"
        + "button.secondary,.button.secondary{background:#22304a;color:#dbe3f2;border-color:var(--line2);box-shadow:none}"
        + "button.danger{background:linear-gradient(180deg,#ef7373,#d24d4d);color:#fff;border-color:#e86a6a;box-shadow:0 4px 14px rgba(227,93,93,.22)}"
        + ".form-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(260px,1fr));gap:4px 18px;align-items:end}"
        + "form h3:first-of-type{margin-top:2px}"
        + ".form-grid label{margin-top:10px}"
        // bang
        + ".table-wrap{overflow:auto;border:1px solid var(--line);border-radius:var(--radius);margin:14px 0;"
        + "background:var(--panel);box-shadow:var(--shadow)}"
        + "table{width:100%;border-collapse:collapse;font-size:13.5px}"
        + "th{position:sticky;top:0;background:#1a2438;color:var(--muted);font-size:12px;text-transform:uppercase;letter-spacing:.6px;"
        + "font-weight:650;text-align:left;padding:11px 14px;border-bottom:1px solid var(--line2);white-space:nowrap}"
        + "td{padding:10px 14px;border-bottom:1px solid #1e2940;vertical-align:top}"
        + "tbody tr:nth-child(even){background:rgba(255,255,255,.015)}tbody tr:hover{background:rgba(229,183,89,.06)}"
        + "tbody tr:last-child td{border-bottom:0}td:first-child{white-space:nowrap}"
        + "td form{display:inline-flex;flex-wrap:wrap;align-items:center;gap:8px;background:none;border:0;box-shadow:none;"
        + "padding:0;margin:0 8px 6px 0}"
        + "td form label{margin:0;font-weight:500;color:var(--muted)}td form input[type=number]{width:84px}"
        + "td form button{margin:0;padding:7px 12px;font-size:12.5px}"
        // chi tiet, thong bao
        + ".details{display:grid;grid-template-columns:repeat(auto-fill,minmax(220px,1fr));gap:14px 20px}"
        + ".details>div{min-width:0}.details dt{font-size:12px;color:var(--muted);text-transform:uppercase;letter-spacing:.5px}"
        + ".details dd{margin:3px 0 0;font-size:15px;font-weight:600;overflow-wrap:anywhere}"
        + ".message,.warning,.msg{display:flex;gap:10px;align-items:flex-start;padding:12px 16px;border-radius:12px;margin:16px 0}"
        + ".warning:before{content:'!';flex:none;width:20px;height:20px;border-radius:50%;display:grid;place-items:center;"
        + "font-weight:800;font-size:13px;color:#1a1405;background:var(--amber);margin-top:1px}"
        + ".message{background:rgba(54,195,154,.12);border:1px solid rgba(54,195,154,.35);color:#9ff0d4}"
        + ".warning{background:rgba(240,167,60,.10);border:1px solid rgba(240,167,60,.35);color:#f7cf8f}"
        + ".msg{background:rgba(93,143,240,.12);border:1px solid rgba(93,143,240,.35);color:#c6d7ff;overflow-wrap:anywhere}"
        + ".msg.err{background:rgba(227,93,93,.12);border-color:rgba(227,93,93,.4);color:#f7b0b0}"
        + "ol.steps{counter-reset:s;list-style:none;padding:0;margin:14px 0}"
        + "ol.steps li{counter-increment:s;position:relative;padding:12px 14px 12px 54px;margin:8px 0;background:var(--panel);"
        + "border:1px solid var(--line);border-radius:12px}"
        + "ol.steps li:before{content:counter(s);position:absolute;left:14px;top:10px;width:28px;height:28px;border-radius:50%;"
        + "display:grid;place-items:center;font-weight:700;color:#1a1405;background:linear-gradient(var(--gold2),var(--gold))}"
        + ".back{display:inline-flex;align-items:center;gap:6px;margin-top:18px;color:var(--muted)}"
        // kho vat pham
        + ".muted{color:var(--muted)}"
        + "form.filters{display:grid;grid-template-columns:2fr 1fr 1.2fr auto;gap:4px 16px;align-items:end}"
        + "form.filters label{margin-top:0}.f-btn{display:flex;gap:8px;align-items:center}.f-btn button,.f-btn .button{margin:0}"
        + ".lv{display:flex;align-items:center;gap:6px}.lv span{color:var(--muted)}"
        + ".chips{display:flex;flex-wrap:wrap;gap:8px;margin:14px 0 4px}"
        + ".chip{display:inline-flex;align-items:center;gap:6px;padding:6px 12px;border-radius:999px;border:1px solid var(--line2);"
        + "background:var(--panel);color:#c3cbdb;font-size:13px;font-weight:500}.chip:hover{text-decoration:none;border-color:var(--gold)}"
        + ".chip b{font-weight:600;color:var(--muted);font-size:12px}.chip.on{background:rgba(229,183,89,.16);border-color:var(--gold);color:var(--gold2)}"
        + ".chip.on b{color:var(--gold2)}.chip.zero{opacity:.45}"
        + ".catalog{display:grid;grid-template-columns:1fr 300px;gap:18px;align-items:start;margin-top:14px}"
        + ".grid-items{display:grid;grid-template-columns:repeat(auto-fill,minmax(230px,1fr));gap:12px}"
        + ".item{--rc:#cfd6e4;display:flex;flex-direction:column;gap:8px;background:linear-gradient(170deg,var(--panel2),var(--panel));"
        + "border:1px solid var(--line);border-top:2px solid var(--rc);border-radius:12px;padding:12px;min-width:0}"
        + ".item:hover{border-color:var(--line2);border-top-color:var(--rc);box-shadow:0 6px 20px rgba(0,0,0,.35)}"
        + ".item-head{display:flex;gap:10px;align-items:center}"
        + ".slot{--rc:#cfd6e4;flex:none;width:46px;height:46px;border-radius:10px;display:grid;place-items:center;"
        + "background:radial-gradient(circle at 50% 35%,#24304a,#0c1220);border:1px solid var(--rc);"
        + "box-shadow:inset 0 0 10px rgba(0,0,0,.6),0 0 8px color-mix(in srgb,var(--rc) 35%,transparent)}"
        + ".slot img{width:32px;height:32px;image-rendering:pixelated;object-fit:contain}"
        + ".slot.sm{width:34px;height:34px;border-radius:8px}.slot.sm img{width:24px;height:24px}"
        + ".item-title{min-width:0}.item-name{font-weight:650;color:var(--rc);line-height:1.3;overflow-wrap:anywhere}"
        + ".item-id{font-size:12px;color:var(--muted);margin-top:2px}.item-id code{font-size:12.5px;user-select:all}"
        + ".item-meta{display:flex;flex-wrap:wrap;gap:5px}.item-meta .badge{font-size:11px;padding:2px 8px}"
        + ".item-meta .badge.rar{color:var(--rc);background:color-mix(in srgb,var(--rc) 14%,transparent)}"
        + ".item-stats{font-size:12.5px;color:#d9c48f}"
        + ".item-desc{font-size:12.5px;color:var(--muted);display:-webkit-box;-webkit-line-clamp:3;-webkit-box-orient:vertical;overflow:hidden}"
        + "form.item-add{display:flex;gap:6px;margin:auto 0 0;padding:0;background:none;border:0;box-shadow:none}"
        + "form.item-add input{width:70px;padding:6px 8px}form.item-add button{margin:0;padding:7px 12px;flex:1;justify-content:center}"
        + ".cart{position:sticky;top:84px;background:linear-gradient(170deg,var(--panel2),var(--panel));border:1px solid rgba(229,183,89,.35);"
        + "border-radius:var(--radius);padding:16px;box-shadow:var(--shadow)}"
        + ".cart h3{margin:0 0 10px;display:flex;align-items:center;gap:8px}.cart h3 .muted{margin-left:auto;font-size:12px}"
        + ".cart ul{list-style:none;margin:0;padding:0}.cart li{display:flex;align-items:center;gap:8px;padding:6px 0;border-bottom:1px solid var(--line)}"
        + ".cart-name{flex:1;min-width:0;font-size:13px;line-height:1.3;overflow-wrap:anywhere}.cart-name small{display:block}"
        + ".cart form{background:none;border:0;box-shadow:none;padding:0;margin:10px 0 0}.cart li form{margin:0}"
        + ".cart form input{margin-bottom:6px}.cart form button{width:100%;justify-content:center;margin-top:4px}"
        + ".cart li form button.x{width:auto;padding:4px 9px;margin:0;font-size:15px;line-height:1}"
        + ".cart .spec{font-size:12px;color:var(--muted);overflow-wrap:anywhere}.cart small{display:block;margin-top:6px}"
        + ".pager{display:flex;flex-wrap:wrap;gap:6px;align-items:center;margin:20px 0}.pager .muted{margin-left:10px;font-size:13px}"
        + "@media(max-width:1100px){.catalog{grid-template-columns:1fr}.cart{position:static}form.filters{grid-template-columns:1fr 1fr}}"
        // trang dang nhap / trang don
        + ".solo{min-height:100vh;display:grid;place-items:center;padding:24px}"
        + ".solo .box{width:100%;max-width:440px;background:linear-gradient(170deg,var(--panel2),var(--panel));"
        + "border:1px solid var(--line);border-radius:20px;padding:30px 30px 26px;box-shadow:0 30px 80px rgba(0,0,0,.5)}"
        + ".solo .box.wide{max-width:560px}.solo .brand{border:0;padding:0 0 6px;margin:0}.solo h1{font-size:20px;margin:16px 0 4px}"
        + ".solo form{background:none;border:0;box-shadow:none;padding:0;margin:8px 0 0}.solo form button{width:100%;justify-content:center;padding:12px}"
        + ".solo .muted{color:var(--muted);font-size:13px}"
        // man hinh hep
        + "@media(max-width:860px){.shell{grid-template-columns:1fr}.side{position:static;height:auto;flex-direction:row;flex-wrap:wrap;"
        + "gap:4px;padding:12px}.brand{width:100%;padding-bottom:10px}.side .foot{display:none}.side a.nav{padding:7px 10px;font-size:13px}"
        + ".top,main{padding-left:16px;padding-right:16px}.top{flex-wrap:wrap;gap:10px}.top h1{font-size:18px;flex-basis:100%}"
        + ".card strong{font-size:22px}}";

    private static final String SVG_OPEN = "<svg width=\"18\" height=\"18\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" "
            + "stroke-width=\"1.8\" stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\">";

    /** Icon net don gian (ve tay, khong dung thu vien ngoai). */
    static String icon(String name) {
        String p;
        switch (name) {
            case "dashboard": p = "<rect x=\"3\" y=\"3\" width=\"7\" height=\"9\" rx=\"1.5\"/><rect x=\"14\" y=\"3\" width=\"7\" height=\"5\" rx=\"1.5\"/>"
                    + "<rect x=\"14\" y=\"12\" width=\"7\" height=\"9\" rx=\"1.5\"/><rect x=\"3\" y=\"16\" width=\"7\" height=\"5\" rx=\"1.5\"/>"; break;
            case "players": p = "<circle cx=\"9\" cy=\"8\" r=\"3.5\"/><path d=\"M2.5 20c.8-3.6 3.4-5.5 6.5-5.5s5.7 1.9 6.5 5.5\"/>"
                    + "<path d=\"M16 4.6a3.5 3.5 0 0 1 0 6.8M18 14.8c1.9.7 3.1 2.4 3.5 5.2\"/>"; break;
            case "payments": p = "<ellipse cx=\"12\" cy=\"6\" rx=\"7\" ry=\"3\"/><path d=\"M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6\"/>"
                    + "<path d=\"M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6\"/>"; break;
            case "gifts": p = "<rect x=\"3\" y=\"8\" width=\"18\" height=\"4\" rx=\"1\"/><path d=\"M5 12v8h14v-8M12 8v12\"/>"
                    + "<path d=\"M12 8C10.5 4 6.5 4 7 6.5S12 8 12 8zM12 8c1.5-4 5.5-4 5-1.5S12 8 12 8z\"/>"; break;
            case "items": p = "<path d=\"M14.5 3.5l6 6-9.5 9.5-6-6z\"/><path d=\"M4 20l3.5-3.5M8.5 9.5l6 6\"/>"; break;
            case "events": p = "<rect x=\"5\" y=\"7\" width=\"14\" height=\"11\" rx=\"3\"/><path d=\"M12 3v4M9 12h.01M15 12h.01M9.5 15.5h5M2 11v3M22 11v3\"/>"; break;
            case "activity": p = "<circle cx=\"12\" cy=\"12\" r=\"8.5\"/><path d=\"M12 7.5V12l3 2\"/>"; break;
            case "rankings": p = "<path d=\"M8 21h8M12 17v4M7 4h10v5a5 5 0 0 1-10 0z\"/><path d=\"M7 6H4a3 3 0 0 0 3 4M17 6h3a3 3 0 0 1-3 4\"/>"; break;
            case "maintenance": p = "<path d=\"M14.7 6.3a4 4 0 0 0-5.4 5.4L3.5 17.5a1.4 1.4 0 0 0 2 2l5.8-5.8a4 4 0 0 0 5.4-5.4l-2.4 2.4-2-2z\"/>"; break;
            case "logout": p = "<path d=\"M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3M10 16l-4-4 4-4M6 12h10\"/>"; break;
            case "server": p = "<rect x=\"3\" y=\"4\" width=\"18\" height=\"7\" rx=\"2\"/><rect x=\"3\" y=\"13\" width=\"18\" height=\"7\" rx=\"2\"/>"
                    + "<path d=\"M7 7.5h.01M7 16.5h.01\"/>"; break;
            case "user": p = "<circle cx=\"12\" cy=\"8\" r=\"4\"/><path d=\"M4 21c1-4.4 4.2-6.5 8-6.5s7 2.1 8 6.5\"/>"; break;
            case "catalog": p = "<path d=\"M3 8l9-5 9 5v8l-9 5-9-5z\"/><path d=\"M3 8l9 5 9-5M12 13v8\"/>"; break;
            case "search": p = "<circle cx=\"11\" cy=\"11\" r=\"6.5\"/><path d=\"M16 16l4.5 4.5\"/>"; break;
            case "back": p = "<path d=\"M15 18l-6-6 6-6\"/>"; break;
            case "check": p = "<path d=\"M5 12.5l4.5 4.5L19 7.5\"/>"; break;
            case "alert": p = "<path d=\"M12 4l9 16H3z\"/><path d=\"M12 10v4M12 17h.01\"/>"; break;
            default: p = "<circle cx=\"12\" cy=\"12\" r=\"3\"/>";
        }
        return SVG_OPEN + p + "</svg>";
    }

    /** Logo rong cuon quanh vien ngoc. */
    static String logo(int size) {
        return "<svg width=\"" + size + "\" height=\"" + size + "\" viewBox=\"0 0 48 48\" aria-hidden=\"true\">"
                + "<defs><linearGradient id=\"lg\" x1=\"0\" y1=\"0\" x2=\"1\" y2=\"1\"><stop offset=\"0\" stop-color=\"#f6d58b\"/>"
                + "<stop offset=\"1\" stop-color=\"#c8902e\"/></linearGradient>"
                + "<radialGradient id=\"lj\" cx=\".4\" cy=\".35\" r=\".7\"><stop offset=\"0\" stop-color=\"#9ff5d8\"/>"
                + "<stop offset=\"1\" stop-color=\"#16916d\"/></radialGradient></defs>"
                + "<rect x=\"1\" y=\"1\" width=\"46\" height=\"46\" rx=\"13\" fill=\"#101826\" stroke=\"url(#lg)\" stroke-width=\"1.5\"/>"
                + "<path d=\"M34 13c-4-3.5-11-3.6-15 .4-4.4 4.3-4 11.6.8 15 3.6 2.5 8.6 2 11.4-1.2 2.2-2.6 2-6.4-.6-8.4-2.2-1.7-5.4-1.3-7 .9\" "
                + "fill=\"none\" stroke=\"url(#lg)\" stroke-width=\"3\" stroke-linecap=\"round\"/>"
                + "<path d=\"M34 13l3.5-3M34 13l4 1.2M19.8 28.4L15 37l6.5-4.6\" fill=\"none\" stroke=\"url(#lg)\" stroke-width=\"2.2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/>"
                + "<circle cx=\"25.2\" cy=\"21.6\" r=\"3.6\" fill=\"url(#lj)\"/></svg>";
    }

    static String brand(String subtitle) {
        return "<div class=\"brand\">" + logo(42) + "<div><b>LONG TINH</b><span>" + subtitle + "</span></div></div>";
    }

    static String head(String title) {
        return "<!doctype html><html lang=\"vi\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<meta name=\"color-scheme\" content=\"dark\"><title>" + title + "</title><style>" + CSS + "</style></head>";
    }

    /** Trang don (dang nhap, loi, nap diem): mot hop giua man hinh. */
    static String solo(String title, String body, boolean wide) {
        return head(title) + "<body><div class=\"solo\"><div class=\"box" + (wide ? " wide" : "") + "\">"
                + brand("Bảng quản trị máy chủ") + body + "</div></div></body></html>";
    }

    /** Boc moi bang trong khung cuon ngang (bang rong tren man hinh hep). */
    static String wrapTables(String html) {
        return html.replace("<table>", "<div class=\"table-wrap\"><table>").replace("</table>", "</table></div>");
    }

    static String badge(String text, String tone) {
        return "<span class=\"badge " + tone + "\">" + text + "</span>";
    }
}

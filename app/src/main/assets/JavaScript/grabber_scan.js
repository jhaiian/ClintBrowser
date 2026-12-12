(function () {
  function grabCollect(doc, out, seen, depth) {
    var base = doc.baseURI;
    function add(raw, kind) {
      if (!raw || out.length >= 6000) return;
      var href;
      try { href = new URL(String(raw).trim(), base).href; } catch (e) { return; }
      if (href.indexOf("http") !== 0) return;
      var hash = href.indexOf("#");
      if (hash > -1) href = href.slice(0, hash);
      var key = kind + "|" + href;
      if (seen[key]) return;
      seen[key] = 1;
      out.push([href, kind]);
    }
    function addSet(set) {
      if (!set || set.indexOf("data:") === 0) return;
      set.split(/,\s+/).forEach(function (part) { add(part.trim().split(/\s+/)[0], "img"); });
    }
    var nodes = doc.querySelectorAll("a[href],area[href],img,video,audio,source,track,iframe,frame,embed,object,link[href],meta[content],[style*='url(']");
    for (var i = 0; i < nodes.length; i++) {
      var el = nodes[i];
      var tag = el.tagName.toLowerCase();
      if (tag === "a" || tag === "area") {
        add(el.getAttribute("href"), "a");
      } else if (tag === "img") {
        add(el.currentSrc || el.getAttribute("src"), "img");
        ["data-src", "data-original", "data-lazy-src"].forEach(function (n) { add(el.getAttribute(n), "img"); });
        addSet(el.getAttribute("srcset"));
        addSet(el.getAttribute("data-srcset"));
      } else if (tag === "video") {
        add(el.currentSrc || el.getAttribute("src"), "video");
        add(el.getAttribute("poster"), "img");
      } else if (tag === "audio") {
        add(el.currentSrc || el.getAttribute("src"), "audio");
      } else if (tag === "source") {
        var type = (el.getAttribute("type") || "").toLowerCase();
        var parent = el.parentElement ? el.parentElement.tagName.toLowerCase() : "";
        var kind = "media";
        if (type.indexOf("video/") === 0 || parent === "video") kind = "video";
        else if (type.indexOf("audio/") === 0 || parent === "audio") kind = "audio";
        else if (type.indexOf("image/") === 0 || parent === "picture") kind = "img";
        add(el.getAttribute("src"), kind);
        addSet(el.getAttribute("srcset"));
      } else if (tag === "track") {
        add(el.getAttribute("src"), "track");
      } else if (tag === "iframe" || tag === "frame") {
        add(el.getAttribute("src"), "frame");
        if (depth < 1) {
          try { if (el.contentDocument) grabCollect(el.contentDocument, out, seen, depth + 1); } catch (e) {}
        }
      } else if (tag === "embed") {
        add(el.getAttribute("src"), "media");
      } else if (tag === "object") {
        add(el.getAttribute("data"), "media");
      } else if (tag === "link") {
        var rel = (el.getAttribute("rel") || "").toLowerCase();
        if (/icon|image_src/.test(rel)) add(el.getAttribute("href"), "img");
      } else if (tag === "meta") {
        var key = (el.getAttribute("property") || el.getAttribute("name") || "").toLowerCase();
        var content = el.getAttribute("content");
        if (/^(og:image|twitter:image)/.test(key)) add(content, "img");
        else if (/^(og:video|twitter:player:stream)/.test(key)) add(content, "video");
        else if (/^og:audio/.test(key)) add(content, "audio");
      }
      var style = el.getAttribute("style");
      if (style && style.indexOf("url(") > -1) {
        var re = /url\(\s*['"]?([^'")]+)['"]?\s*\)/g;
        var found;
        while ((found = re.exec(style))) add(found[1], "img");
      }
    }
  }
  try {
    var items = [];
    grabCollect(document, items, {}, 0);
    return JSON.stringify({ u: location.href, t: document.title || "", l: items });
  } catch (e) {
    return null;
  }
})();

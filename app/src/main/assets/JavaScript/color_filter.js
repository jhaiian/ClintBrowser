(function (cfg) {
    if (window !== window.top) return;
    var api = window.__clintCfx;
    if (!api) {
        if (!cfg || !cfg.m) return;
        var OVERLAY_ID = "__clint_cfx";
        var FILTERS = { grayscale: "grayscale(1)", sepia: "sepia(1)", black_white: "grayscale(1) contrast(1000%)" };
        var LAYERS = {
            grayscale: [["color", "rgb(128,128,128)"]],
            sepia: [["color", "rgb(172,153,120)"]],
            black_white: [
                ["color", "rgb(128,128,128)"],
                ["overlay", "rgb(77,77,77)"],
                ["overlay", "rgb(255,255,255)"],
                ["overlay", "rgb(0,0,0)"],
                ["overlay", "rgb(255,255,255)"]
            ]
        };
        var state = null;
        var key = "";
        var applied = "";
        var appliedFor = "";
        var observer = null;
        var watchedRoot = null;
        var MEDIA = "img, video, canvas, input[type=image]";
        var MAX_HOLES = 300;
        var frame = 0;
        var measureNext = true;
        var size = null;
        var tracking = false;
        var contentObserver = null;
        var sizeObserver = null;

        var channel = function (v) {
            var n = Number(v);
            if (!(n >= 0)) n = 0;
            if (n > 1) n = 1;
            return Math.round(n * 255);
        };

        var layerSpecs = function () {
            if (state.m === "monochrome") {
                var t = state.t || [0.5, 0.5, 0.5];
                return [["color", "rgb(" + channel(t[0]) + "," + channel(t[1]) + "," + channel(t[2]) + ")"]];
            }
            return LAYERS[state.m] || [];
        };

        var buildOverlay = function (spec, index) {
            var el = document.createElement("div");
            el.setAttribute("id", OVERLAY_ID + index);
            el.setAttribute("aria-hidden", "true");
            el.setAttribute("data-cfx", "1");
            el.setAttribute("data-k", key);
            var props = [
                ["top", "0"], ["left", "0"], ["margin", "0"], ["padding", "0"], ["border", "0"],
                ["z-index", "2147483647"], ["pointer-events", "none"], ["display", "block"], ["opacity", "1"],
                ["background", spec[1]], ["mix-blend-mode", spec[0]]
            ];
            if (state.i) {
                props.push(["position", "absolute"], ["width", "0"], ["height", "0"]);
            } else {
                props.push(["position", "fixed"], ["inset", "0"], ["right", "0"], ["bottom", "0"], ["width", "auto"], ["height", "auto"]);
            }
            props.forEach(function (p) { el.style.setProperty(p[0], p[1], "important"); });
            return el;
        };

        var overlays = function () {
            return Array.prototype.slice.call(document.querySelectorAll("[data-cfx]"));
        };

        var shown = function (n, r, vw, vh) {
            var s = getComputedStyle(n);
            if (s.visibility === "hidden" || s.opacity === "0") return false;
            var cx = r.left + r.width / 2;
            var cy = r.top + r.height / 2;
            if (cx < 0 || cy < 0 || cx >= vw || cy >= vh) return true;
            var top = document.elementFromPoint(cx, cy);
            return !top || top === n || n.contains(top);
        };

        var layout = function (measure) {
            var els = overlays();
            var root = document.documentElement;
            if (!els.length || !root || !state || !state.i) return;
            var vw = window.innerWidth;
            var vh = window.innerHeight;
            if (measure || !size) {
                els.forEach(function (el) { el.style.setProperty("display", "none", "important"); });
                var body = document.body;
                size = {
                    w: Math.max(root.scrollWidth, body ? body.scrollWidth : 0, vw),
                    h: Math.max(root.scrollHeight, body ? body.scrollHeight : 0, vh)
                };
                els.forEach(function (el) {
                    el.style.setProperty("display", "block", "important");
                    el.style.setProperty("width", size.w + "px", "important");
                    el.style.setProperty("height", size.h + "px", "important");
                });
            }
            var w = size.w;
            var h = size.h;
            var sx = window.pageXOffset;
            var sy = window.pageYOffset;
            var list = document.querySelectorAll(MEDIA);
            var holes = [];
            for (var i = 0; i < list.length && holes.length < MAX_HOLES; i++) {
                var n = list[i];
                var r = n.getBoundingClientRect();
                if (r.width < 2 || r.height < 2) continue;
                if (r.bottom < -vh || r.top > vh * 2 || r.right < -vw || r.left > vw * 2) continue;
                var x1 = Math.max(0, Math.round(r.left + sx));
                var y1 = Math.max(0, Math.round(r.top + sy));
                var x2 = Math.min(w, Math.round(r.right + sx));
                var y2 = Math.min(h, Math.round(r.bottom + sy));
                if (x2 <= x1 || y2 <= y1) continue;
                var covered = false;
                for (var j = 0; j < holes.length; j++) {
                    var o = holes[j];
                    if (x1 >= o[0] && y1 >= o[1] && x2 <= o[2] && y2 <= o[3]) {
                        covered = true;
                        break;
                    }
                }
                if (covered || !shown(n, r, vw, vh)) continue;
                holes.push([x1, y1, x2, y2]);
            }
            var path = "M0 0H" + w + "V" + h + "H0Z";
            holes.forEach(function (o) {
                path += "M" + o[0] + " " + o[1] + "H" + o[2] + "V" + o[3] + "H" + o[0] + "Z";
            });
            var clip = 'path(evenodd, "' + path + '")';
            els.forEach(function (el) { el.style.setProperty("clip-path", clip, "important"); });
        };

        var schedule = function (measure) {
            if (measure) measureNext = true;
            if (frame) return;
            frame = requestAnimationFrame(function () {
                frame = 0;
                var m = measureNext;
                measureNext = false;
                try { layout(m); } catch (e) {}
            });
        };

        var onScroll = function () { schedule(false); };

        var onChange = function () { schedule(true); };

        var track = function (root) {
            if (tracking) return;
            tracking = true;
            window.addEventListener("scroll", onScroll, { capture: true, passive: true });
            window.addEventListener("resize", onChange, true);
            window.addEventListener("load", onChange, true);
            if (window.MutationObserver) {
                contentObserver = new MutationObserver(onChange);
                contentObserver.observe(root, { childList: true, subtree: true });
            }
            if (window.ResizeObserver) {
                sizeObserver = new ResizeObserver(onChange);
                sizeObserver.observe(root);
            }
        };

        var untrack = function () {
            if (!tracking) return;
            tracking = false;
            window.removeEventListener("scroll", onScroll, true);
            window.removeEventListener("resize", onChange, true);
            window.removeEventListener("load", onChange, true);
            if (contentObserver) {
                contentObserver.disconnect();
                contentObserver = null;
            }
            if (sizeObserver) {
                sizeObserver.disconnect();
                sizeObserver = null;
            }
            if (frame) {
                cancelAnimationFrame(frame);
                frame = 0;
            }
            size = null;
            measureNext = true;
        };

        var removeOverlay = function () {
            overlays().forEach(function (el) { el.remove(); });
        };

        var clearFilter = function (root) {
            if (root && applied && root.style.getPropertyValue("filter") === applied) root.style.removeProperty("filter");
            applied = "";
            appliedFor = "";
        };

        var ensure = function () {
            var root = document.documentElement;
            if (!root || !state) return;
            if (root !== watchedRoot && observer) {
                watchedRoot = root;
                observer.observe(root, { attributes: true, attributeFilter: ["style"], childList: true });
            }
            if (state.m === "monochrome" || state.i) {
                clearFilter(root);
                var specs = layerSpecs();
                var els = overlays();
                var valid = els.length === specs.length && els.every(function (el) { return el.getAttribute("data-k") === key; });
                if (!valid) {
                    removeOverlay();
                    els = specs.map(buildOverlay);
                }
                els.forEach(function (el) {
                    if (el.parentNode !== root) root.appendChild(el);
                });
                if (state.i) {
                    track(root);
                    schedule(true);
                } else {
                    untrack();
                }
                return;
            }
            untrack();
            removeOverlay();
            var value = FILTERS[state.m];
            if (!value) return;
            if (appliedFor === value && applied && root.style.getPropertyValue("filter") === applied && root.style.getPropertyPriority("filter") === "important") return;
            root.style.setProperty("filter", value, "important");
            applied = root.style.getPropertyValue("filter");
            appliedFor = value;
        };

        var clear = function () {
            if (observer) {
                observer.disconnect();
                observer = null;
            }
            watchedRoot = null;
            untrack();
            removeOverlay();
            clearFilter(document.documentElement);
        };

        var watch = function () {
            if (observer) return;
            observer = new MutationObserver(function () { ensure(); });
            observer.observe(document, { childList: true });
            watchedRoot = null;
        };

        document.addEventListener("DOMContentLoaded", function () { ensure(); });

        api = {
            set: function (next) {
                if (!next || !next.m) {
                    state = null;
                    key = "";
                    clear();
                    return;
                }
                var nextKey = next.m + ":" + (next.t || []).join(",") + ":" + (next.i ? 1 : 0);
                if (state && nextKey === key) return;
                state = next;
                key = nextKey;
                appliedFor = "";
                watch();
                ensure();
            }
        };
        try {
            Object.defineProperty(window, "__clintCfx", { value: api, configurable: true });
        } catch (e) {
            return;
        }
    }
    api.set(cfg);
})(__CLINT_CFX__);

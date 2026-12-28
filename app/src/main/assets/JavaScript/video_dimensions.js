(function(){
    function collect(root, out) {
        if (!root || !root.querySelectorAll) return out;
        if (root.tagName === 'VIDEO') out.push(root);
        var videos = root.querySelectorAll('video');
        for (var i = 0; i < videos.length; i++) out.push(videos[i]);
        if (root.shadowRoot) collect(root.shadowRoot, out);
        var all = root.querySelectorAll('*');
        for (var j = 0; j < all.length; j++) {
            if (all[j].shadowRoot) collect(all[j].shadowRoot, out);
        }
        return out;
    }
    function fullscreenTarget() {
        var el = document.fullscreenElement || document.webkitFullscreenElement || null;
        while (el && el.shadowRoot && el.shadowRoot.fullscreenElement) el = el.shadowRoot.fullscreenElement;
        return el;
    }
    function visibleArea(v) {
        var r = v.getBoundingClientRect();
        var w = Math.min(r.right, window.innerWidth) - Math.max(r.left, 0);
        var h = Math.min(r.bottom, window.innerHeight) - Math.max(r.top, 0);
        return w > 0 && h > 0 ? w * h : 0;
    }
    function pick(list) {
        var best = null, bestScore = -1, bestArea = -1;
        for (var i = 0; i < list.length; i++) {
            var v = list[i], a = visibleArea(v), s = 0;
            if (v.videoWidth > 0 && v.videoHeight > 0) s += 8;
            if (!v.paused && !v.ended) s += 4;
            if (a > 0) s += 2;
            if (s > bestScore || (s === bestScore && a > bestArea)) { best = v; bestScore = s; bestArea = a; }
        }
        return best;
    }
    function isFrame(el) {
        return !!el && (el.tagName === 'IFRAME' || el.tagName === 'FRAME');
    }
    function measure() {
        try {
            var fs = fullscreenTarget();
            if (isFrame(fs)) return window.__clintFsSize || '0,0';
            var v = pick(collect(fs || document, []));
            if (!v) return fs ? 'none' : '0,0';
            return v.videoWidth > 0 && v.videoHeight > 0 ? v.videoWidth + ',' + v.videoHeight : '0,0';
        } catch (e) {
            return '0,0';
        }
    }
    function report() {
        var fs = fullscreenTarget();
        if (fs && !isFrame(fs)) window.top.postMessage({ __clintFsSize: measure() }, '*');
    }
    function watch() {
        if (window === window.top) {
            window.addEventListener('message', function(e) {
                if (e.data && typeof e.data.__clintFsSize === 'string') window.__clintFsSize = e.data.__clintFsSize;
            });
            document.addEventListener('fullscreenchange', function() {
                if (!fullscreenTarget()) window.__clintFsSize = null;
            }, true);
        } else {
            document.addEventListener('fullscreenchange', function() {
                report();
                setTimeout(report, 300);
            }, true);
        }
        var bridge = window.ClintVideoBridge;
        if (!bridge || !window.ScreenOrientation) return;
        ScreenOrientation.prototype.lock = function(type) {
            if (!fullscreenTarget()) return Promise.reject(new DOMException('Fullscreen required', 'SecurityError'));
            bridge.lockOrientation(String(type));
            return Promise.resolve();
        };
        ScreenOrientation.prototype.unlock = function() {
            bridge.unlockOrientation();
        };
    }
    if (!window.__clintFsSizeWatched) {
        window.__clintFsSizeWatched = true;
        watch();
    }
    return measure();
})()

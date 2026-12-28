(function() {
    var D = window.ClintDevTools;
    if (!D || !D.net || window.__clintDevToolsNetworkInstalled || typeof PerformanceObserver !== 'function') return;
    window.__clintDevToolsNetworkInstalled = true;

    var TYPES = {
        script: 'script',
        css: 'stylesheet',
        link: 'stylesheet',
        img: 'image',
        image: 'image',
        fetch: 'xhr',
        xmlhttprequest: 'xhr',
        iframe: 'frame',
        frame: 'frame',
        audio: 'media',
        video: 'media',
        track: 'media',
        beacon: 'beacon',
        navigation: 'document'
    };

    function report(entry) {
        try {
            var transfer = entry.transferSize || 0;
            var decoded = entry.decodedBodySize || 0;
            var size = transfer > 0 ? transfer : (decoded > 0 ? decoded : -1);
            var type = entry.entryType === 'navigation' ? 'document' : (TYPES[entry.initiatorType] || 'other');
            D.net(entry.name, type, entry.responseStatus || 0, size, entry.duration || 0, transfer === 0 && decoded > 0);
        } catch (e) {}
    }

    ['resource', 'navigation'].forEach(function(kind) {
        try {
            new PerformanceObserver(function(list) {
                list.getEntries().forEach(report);
            }).observe({ type: kind, buffered: true });
        } catch (e) {}
    });
})();

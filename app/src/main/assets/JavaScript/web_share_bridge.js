(function() {
    var bridge = window.ClintShareBridge;
    if (!bridge || !window.isSecureContext || window !== window.top || navigator.share) return;

    function asText(value) {
        return value === undefined ? '' : String(value);
    }

    function prepare(data) {
        if (!data || (data.files && data.files.length)) return null;
        if (data.title === undefined && data.text === undefined && data.url === undefined) return null;
        var url = '';
        if (data.url !== undefined) {
            try {
                url = new URL(data.url, document.baseURI).href;
            } catch (e) {
                return null;
            }
            if (!/^https?:/i.test(url)) return null;
        }
        return { title: asText(data.title), text: asText(data.text), url: url };
    }

    function share(data) {
        var content = prepare(data);
        if (!content) return Promise.reject(new TypeError('Nothing to share'));
        var activation = navigator.userActivation;
        if (activation && !activation.isActive) {
            return Promise.reject(new DOMException('Sharing needs a tap on the page', 'NotAllowedError'));
        }
        bridge.share(content.title, content.text, content.url);
        return Promise.resolve();
    }

    function canShare(data) {
        return prepare(data) !== null;
    }

    try {
        Object.defineProperty(Navigator.prototype, 'share', { value: share, writable: true, enumerable: true, configurable: true });
        Object.defineProperty(Navigator.prototype, 'canShare', { value: canShare, writable: true, enumerable: true, configurable: true });
    } catch (e) {}
})();

(function (cfg) {
  var w = window;
  var doc = document;
  var bridge = w.ClintUserScriptBridge;
  var port = w.ClintUserScriptPort;
  var ready = !!(bridge && port);
  var apply = Reflect.apply;
  var define = Object.defineProperty;
  var createObject = Object.create;
  var assign = Object.assign;
  var hasOwn = Object.prototype.hasOwnProperty;
  var isView = ArrayBuffer.isView;
  var stringify = JSON.stringify;
  var parse = JSON.parse;
  var later = w.setTimeout;
  var PromiseCtor = w.Promise;
  var UrlCtor = w.URL;
  var RegExpCtor = w.RegExp;
  var BlobCtor = w.Blob;
  var ResponseCtor = w.Response;
  var FormDataCtor = w.FormData;
  var SearchParamsCtor = w.URLSearchParams;
  var ArrayBufferCtor = w.ArrayBuffer;
  var Uint8 = w.Uint8Array;
  var Uint32 = w.Uint32Array;
  var DOMParserCtor = w.DOMParser;
  var FileReaderCtor = w.FileReader;
  var TextDecoderCtor = w.TextDecoder;
  var fetchFn = w.fetch;
  var toBase64 = w.btoa;
  var fromBase64 = w.atob;
  var fromCharCode = String.fromCharCode;
  var cryptoObj = w.crypto;
  var randomValues = cryptoObj.getRandomValues;
  var addListener = w.EventTarget.prototype.addEventListener;
  var consoleObj = w.console;
  var logInfo = consoleObj.log;
  var logError = consoleObj.error;
  var top = w.self === w.top;
  var seen = 0;
  var calls = blank();
  var portPost = null;

  function blank() {
    return createObject(null);
  }

  function owns(target, key) {
    return apply(hasOwn, target, [key]);
  }

  function report(label, error) {
    apply(logError, consoleObj, ['[UserScript] ' + label, error]);
  }

  function randomId() {
    var bytes = new Uint32(4);
    apply(randomValues, cryptoObj, [bytes]);
    return bytes[0].toString(36) + bytes[1].toString(36) + bytes[2].toString(36) + bytes[3].toString(36);
  }

  function call(name, args) {
    return apply(calls[name], bridge, args);
  }

  function post(message) {
    apply(portPost, port, [stringify(message)]);
  }

  function message(op, token) {
    var out = blank();
    out.op = op;
    out.t = token;
    out.doc = docId;
    return out;
  }

  function readJson(raw, fallback) {
    if (raw == null) return fallback;
    try {
      return parse(raw);
    } catch (error) {
      return fallback;
    }
  }

  function decodeBase64(text) {
    var binary = fromBase64(text || '');
    var bytes = new Uint8(binary.length);
    for (var i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
    return bytes;
  }

  function encodeBase64(buffer) {
    var bytes = new Uint8(buffer);
    var binary = '';
    for (var i = 0; i < bytes.length; i += 32768) binary += apply(fromCharCode, null, bytes.subarray(i, i + 32768));
    return toBase64(binary);
  }

  function parseDocument(text, mime) {
    try {
      return new DOMParserCtor().parseFromString(text, /xml/i.test(mime) ? 'text/xml' : 'text/html');
    } catch (error) {
      return null;
    }
  }

  function resolveUrl(url) {
    return new UrlCtor(String(url), location.href).href;
  }

  function plainHeaders(headers) {
    var out = blank();
    if (!headers) return out;
    for (var key in headers) {
      if (owns(headers, key)) out[key] = String(headers[key]);
    }
    return out;
  }

  function isBodyObject(data) {
    return (BlobCtor && data instanceof BlobCtor) ||
      (FormDataCtor && data instanceof FormDataCtor) ||
      (SearchParamsCtor && data instanceof SearchParamsCtor) ||
      data instanceof ArrayBufferCtor ||
      isView(data);
  }

  var docId = randomId();
  var incognito = false;
  var requests = blank();
  var watchers = blank();
  var menu = blank();

  if (ready) {
    ['isIncognito', 'getValue', 'setValue', 'deleteValue', 'listValues', 'valueSeq', 'valueChanges', 'take', 'abort',
      'takeMenu', 'notify', 'download', 'downloadData', 'openTab', 'closeTab', 'setClipboard'].forEach(function (name) {
      calls[name] = bridge[name];
    });
    portPost = port.postMessage;
    incognito = !!call('isIncognito', []);
    apply(port.addEventListener, port, ['message', function (event) {
      var data = String(event.data);
      var arg = data.slice(2);
      var kind = data.charAt(0);
      if (kind === 'x' && owns(requests, arg)) requests[arg]();
      else if (kind === 'v' && owns(watchers, arg)) watchers[arg].poll();
      else if (kind === 'm') runMenu();
    }]);
    if (top) {
      post(message('begin', cfg.token));
      apply(addListener, w, ['pageshow', function (event) {
        if (!event.persisted) return;
        post(message('begin', cfg.token));
        for (var id in menu) announceMenu(id);
      }]);
    }
  }

  function announceMenu(id) {
    var entry = menu[id];
    var out = message('menu', entry.token);
    out.id = id;
    out.caption = entry.caption;
    post(out);
  }

  function runMenu() {
    var id = call('takeMenu', [cfg.token, docId]);
    if (id == null || !owns(menu, id)) return;
    try {
      menu[id].onClick();
    } catch (error) {
      report('menu command failed', error);
    }
  }

  function matchesAny(patterns, href, bare) {
    for (var i = 0; i < patterns.length; i++) {
      var pattern = patterns[i];
      try {
        if (new RegExpCtor(pattern.s, pattern.f).test(pattern.w ? href : bare)) return true;
      } catch (error) {
        report('invalid pattern ' + pattern.s, error);
      }
    }
    return false;
  }

  function shouldRun(c) {
    if (c.noframes && !top) return false;
    var href = String(location.href);
    var bare = href.split('#')[0];
    if (matchesAny(c.exclude, href, bare)) return false;
    return c.match.length === 0 || matchesAny(c.match, href, bare);
  }

  function schedule(runAt, main, name) {
    function start() {
      try {
        apply(main, w, []);
      } catch (error) {
        report(name + ' failed', error);
      }
    }
    function whenParsed(callback) {
      if (doc.readyState !== 'loading') callback();
      else apply(addListener, doc, ['DOMContentLoaded', callback, { once: true }]);
    }
    if (runAt === 'document-start') start();
    else if (runAt === 'document-end') whenParsed(start);
    else whenParsed(function () { later(start, 0); });
  }

  function createApi(c) {
    var token = c.token;
    var name = c.info.name;
    var resources = c.resources;
    var watcher = null;

    var info = {
      script: c.info,
      scriptMetaStr: c.metaStr,
      scriptHandler: 'ClintBrowser',
      version: '1.0',
      scriptWillUpdate: c.updatable,
      isIncognito: incognito,
      downloadMode: 'native'
    };

    function log() {
      apply(logInfo, consoleObj, arguments);
    }

    function appendWhenReady(element, parent) {
      var target = parent || doc.head || doc.documentElement;
      if (target) {
        target.appendChild(element);
        return;
      }
      apply(addListener, doc, ['DOMContentLoaded', function () {
        (doc.head || doc.documentElement).appendChild(element);
      }, { once: true }]);
    }

    function addStyle(css) {
      var style = doc.createElement('style');
      style.setAttribute('data-userscript', name);
      style.textContent = String(css);
      appendWhenReady(style);
      return style;
    }

    function addElement(parentOrTag, tagOrAttributes, attributes) {
      var parent = null;
      var tag = parentOrTag;
      var attrs = tagOrAttributes;
      if (typeof parentOrTag !== 'string') {
        parent = parentOrTag;
        tag = tagOrAttributes;
        attrs = attributes;
      }
      var element = doc.createElement(tag);
      attrs = attrs || {};
      for (var key in attrs) {
        if (!owns(attrs, key)) continue;
        if (key === 'textContent') element.textContent = attrs[key];
        else element.setAttribute(key, attrs[key]);
      }
      appendWhenReady(element, parent);
      return element;
    }

    function getValue(key, fallback) {
      return readJson(call('getValue', [token, String(key)]), fallback);
    }

    function deleteValue(key) {
      call('deleteValue', [token, docId, String(key)]);
    }

    function setValue(key, value) {
      var json = value === undefined ? undefined : stringify(value);
      if (json === undefined) {
        deleteValue(key);
        return;
      }
      call('setValue', [token, docId, String(key), json]);
    }

    function listValues() {
      return readJson(call('listValues', [token]), []);
    }

    function watch() {
      if (watcher) return watcher;
      watcher = blank();
      watcher.seq = call('valueSeq', [token]);
      watcher.listeners = blank();
      watcher.poll = function () {
        var changes = readJson(call('valueChanges', [token, watcher.seq]), []);
        for (var i = 0; i < changes.length; i++) {
          var change = changes[i];
          watcher.seq = change.seq;
          var oldValue = readJson(change.o, undefined);
          var newValue = readJson(change.n, undefined);
          var remote = change.d !== docId;
          for (var id in watcher.listeners) {
            var listener = watcher.listeners[id];
            if (listener.key !== change.k) continue;
            try {
              listener.callback(change.k, oldValue, newValue, remote);
            } catch (error) {
              report(name + ' value listener failed', error);
            }
          }
        }
      };
      watchers[c.key] = watcher;
      post(message('listen', token));
      return watcher;
    }

    function addValueChangeListener(key, callback) {
      var id = randomId();
      var listener = blank();
      listener.key = String(key);
      listener.callback = callback;
      watch().listeners[id] = listener;
      return id;
    }

    function removeValueChangeListener(id) {
      if (watcher) delete watcher.listeners[id];
    }

    function notification(details, title, image, onclick) {
      var options = typeof details === 'string' ? { text: details, title: title, image: image, onclick: onclick } : (details || {});
      call('notify', [token, typeof options.title === 'string' ? options.title : '', String(options.text || ''), String(location.hostname || '')]);
      if (typeof options.ondone === 'function') later(options.ondone, 0);
    }

    function openInTab(url, options) {
      var active = typeof options === 'boolean' ? !options : !!(options && (options.active === true || options.loadInBackground === false));
      var handle = null;
      try {
        handle = call('openTab', [token, resolveUrl(url), active]);
      } catch (error) {
        report(name + ' could not open ' + url, error);
      }
      var tab = {
        closed: handle == null,
        onclose: null,
        close: function () {
          if (tab.closed) return;
          tab.closed = true;
          call('closeTab', [token, handle]);
          if (typeof tab.onclose === 'function') tab.onclose();
        }
      };
      return tab;
    }

    function setClipboard(data, type, callback) {
      var kind = typeof type === 'string' ? type : (type && type.type) || 'text';
      var mime = (type && typeof type === 'object' && type.mimetype) || (kind === 'html' ? 'text/html' : 'text/plain');
      call('setClipboard', [token, String(data), String(mime)]);
      if (typeof callback === 'function') later(callback, 0);
    }

    function download(details, filename) {
      var options = typeof details === 'string' ? { url: details, name: filename } : (details || {});
      var url = String(options.url || '');
      var fileName = String(options.name || '');
      function fire(handler, payload) {
        if (typeof options[handler] !== 'function') return;
        try {
          options[handler](payload);
        } catch (error) {
          report(name + ' ' + handler + ' failed', error);
        }
      }
      if (/^(blob|data):/i.test(url)) {
        apply(fetchFn, w, [url]).then(function (response) {
          return response.blob();
        }).then(function (blob) {
          var reader = new FileReaderCtor();
          reader.onloadend = function () {
            call('downloadData', [token, String(reader.result).split(',')[1] || '', fileName || 'download', blob.type || 'application/octet-stream']);
            fire('onload', {});
          };
          reader.readAsDataURL(blob);
        }, function () {
          fire('onerror', { error: 'not_succeeded', details: 'not_succeeded' });
        });
        return { abort: function () {} };
      }
      var error = null;
      try {
        var job = blank();
        job.url = resolveUrl(url);
        job.name = fileName;
        job.headers = plainHeaders(options.headers);
        job.page = String(location.href);
        error = call('download', [token, stringify(job)]);
      } catch (failure) {
        error = 'not_supported';
      }
      later(function () {
        if (error) fire('onerror', { error: error, details: error });
        else fire('onload', {});
      }, 0);
      return { abort: function () {} };
    }

    function request(details) {
      var d = details || {};
      var id = randomId();
      var finished = false;
      var responseType = String(d.responseType || '').toLowerCase();
      var binary = responseType === 'arraybuffer' || responseType === 'blob';

      function fire(handler, payload) {
        if (typeof d[handler] !== 'function') return;
        try {
          apply(d[handler], d, [payload]);
        } catch (error) {
          report(name + ' ' + handler + ' failed', error);
        }
      }

      function emptyResponse(error) {
        return {
          error: error,
          status: 0,
          statusText: '',
          readyState: 4,
          finalUrl: '',
          responseHeaders: '',
          response: null,
          responseText: '',
          context: d.context
        };
      }

      function settle() {
        if (finished) return false;
        finished = true;
        delete requests[id];
        return true;
      }

      function fail(error) {
        if (!settle()) return;
        var response = emptyResponse(error);
        fire(error === 'timeout' ? 'ontimeout' : 'onerror', response);
        fire('onloadend', response);
      }

      function buildResponse(result) {
        var text = binary ? '' : result.text;
        var body;
        if (responseType === 'arraybuffer') body = decodeBase64(result.body64).buffer;
        else if (responseType === 'blob') body = new BlobCtor([decodeBase64(result.body64)], { type: result.mime });
        else if (responseType === 'json') body = readJson(text, undefined);
        else if (responseType === 'document') body = parseDocument(text, result.mime);
        else body = text;
        var response = {
          status: result.status,
          statusText: result.statusText,
          readyState: 4,
          finalUrl: result.finalUrl,
          responseHeaders: result.responseHeaders,
          response: body,
          responseText: text,
          context: d.context
        };
        define(response, 'responseXML', {
          enumerable: true,
          get: function () {
            return !binary && /xml/i.test(result.mime) ? parseDocument(text, result.mime) : null;
          }
        });
        return response;
      }

      function complete(result) {
        if (result.error) {
          fail(result.error);
          return;
        }
        if (!settle()) return;
        var response = buildResponse(result);
        fire('onreadystatechange', response);
        fire('onprogress', {
          lengthComputable: true,
          loaded: result.size,
          total: result.size,
          readyState: 4,
          status: result.status,
          context: d.context
        });
        fire('onload', response);
        fire('onloadend', response);
      }

      var payload = message('xhr', token);
      payload.id = id;
      try {
        payload.url = resolveUrl(d.url);
      } catch (error) {
        later(function () { fail('invalid url'); }, 0);
        return { abort: function () {} };
      }
      payload.method = String(d.method || 'GET').toUpperCase();
      payload.headers = plainHeaders(d.headers);
      payload.timeout = +d.timeout || 0;
      payload.anonymous = !!d.anonymous;
      payload.binary = binary;
      payload.overrideMimeType = d.overrideMimeType ? String(d.overrideMimeType) : '';
      payload.user = d.user != null ? String(d.user) : '';
      payload.password = d.password != null ? String(d.password) : '';
      payload.cookie = d.cookie ? String(d.cookie) : '';

      requests[id] = function () {
        var raw = call('take', [token, id]);
        if (raw != null) complete(readJson(raw, { error: 'invalid response' }));
      };
      later(function () { fire('onloadstart', { readyState: 1, context: d.context }); }, 0);

      function send() {
        if (!finished) post(payload);
      }

      var data = d.data;
      if (data == null) {
        send();
      } else if (typeof data === 'string') {
        payload.data = data;
        send();
      } else if (isBodyObject(data)) {
        var body = new ResponseCtor(data);
        var type = body.headers.get('content-type');
        if (type) payload.contentType = type;
        body.arrayBuffer().then(function (buffer) {
          payload.data64 = encodeBase64(buffer);
          send();
        }, function () {
          fail('invalid data');
        });
      } else {
        payload.data = stringify(data);
        send();
      }

      return {
        abort: function () {
          if (!settle()) return;
          call('abort', [token, id]);
          var response = emptyResponse('aborted');
          fire('onabort', response);
          fire('onloadend', response);
        }
      };
    }

    function requestAsync(details) {
      var original = details || {};
      var d = assign({}, original);
      var control = null;
      var promise = new PromiseCtor(function (resolve, reject) {
        d.onload = function (response) {
          try {
            if (typeof original.onload === 'function') apply(original.onload, original, [response]);
          } finally {
            resolve(response);
          }
        };
        ['onerror', 'ontimeout', 'onabort'].forEach(function (handler) {
          d[handler] = function (response) {
            try {
              if (typeof original[handler] === 'function') apply(original[handler], original, [response]);
            } finally {
              reject(response);
            }
          };
        });
        control = request(d);
      });
      promise.abort = function () {
        if (control) control.abort();
      };
      return promise;
    }

    function getResourceText(resourceName) {
      var resource = owns(resources, resourceName) ? resources[resourceName] : null;
      if (!resource) return undefined;
      try {
        return new TextDecoderCtor().decode(decodeBase64(resource.base64));
      } catch (error) {
        return undefined;
      }
    }

    function getResourceURL(resourceName) {
      var resource = owns(resources, resourceName) ? resources[resourceName] : null;
      return resource ? 'data:' + resource.mime + ';base64,' + resource.base64 : undefined;
    }

    function menuKey(id) {
      var raw = String(id);
      return raw.indexOf(c.key + ':') === 0 ? raw : c.key + ':' + raw;
    }

    function registerMenuCommand(caption, onClick, options) {
      var settings = options && typeof options === 'object' ? options : {};
      var key = menuKey(settings.id != null ? settings.id : randomId());
      var entry = blank();
      entry.token = token;
      entry.caption = String(caption);
      entry.onClick = onClick;
      menu[key] = entry;
      if (top && ready) announceMenu(key);
      return settings.id != null ? settings.id : key;
    }

    function unregisterMenuCommand(id) {
      var key = menuKey(id);
      if (!owns(menu, key)) return;
      delete menu[key];
      if (!top || !ready) return;
      var out = message('unmenu', token);
      out.id = key;
      post(out);
    }

    function resolved(value) {
      return PromiseCtor.resolve(value);
    }

    var gm = {
      info: info,
      log: function () { apply(log, null, arguments); return resolved(); },
      getValue: function (key, fallback) { return resolved(getValue(key, fallback)); },
      setValue: function (key, value) { setValue(key, value); return resolved(); },
      deleteValue: function (key) { deleteValue(key); return resolved(); },
      listValues: function () { return resolved(listValues()); },
      addValueChangeListener: function (key, callback) { return resolved(addValueChangeListener(key, callback)); },
      removeValueChangeListener: function (id) { removeValueChangeListener(id); return resolved(); },
      addStyle: function (css) { return resolved(addStyle(css)); },
      addElement: function (a, b, e) { return resolved(addElement(a, b, e)); },
      openInTab: function (url, options) { return resolved(openInTab(url, options)); },
      setClipboard: function (data, type) { setClipboard(data, type); return resolved(); },
      notification: function (details, title, image, onclick) { notification(details, title, image, onclick); return resolved(); },
      xmlHttpRequest: requestAsync,
      download: function (details, filename) { download(details, filename); return resolved(); },
      getResourceText: function (resourceName) { return resolved(getResourceText(resourceName)); },
      getResourceUrl: function (resourceName) { return resolved(getResourceURL(resourceName)); },
      getResourceURL: function (resourceName) { return resolved(getResourceURL(resourceName)); },
      registerMenuCommand: function (caption, onClick, options) { return resolved(registerMenuCommand(caption, onClick, options)); },
      unregisterMenuCommand: function (id) { unregisterMenuCommand(id); return resolved(); }
    };

    return {
      run: function (main) { schedule(c.runAt, main, name); },
      GM: gm,
      GM_info: info,
      GM_log: log,
      GM_addStyle: addStyle,
      GM_addElement: addElement,
      GM_getValue: getValue,
      GM_setValue: setValue,
      GM_deleteValue: deleteValue,
      GM_listValues: listValues,
      GM_addValueChangeListener: addValueChangeListener,
      GM_removeValueChangeListener: removeValueChangeListener,
      GM_openInTab: openInTab,
      GM_setClipboard: setClipboard,
      GM_notification: notification,
      GM_xmlhttpRequest: request,
      GM_xmlHttpRequest: request,
      GM_download: download,
      GM_getResourceText: getResourceText,
      GM_getResourceURL: getResourceURL,
      GM_registerMenuCommand: registerMenuCommand,
      GM_unregisterMenuCommand: unregisterMenuCommand
    };
  }

  function seal() {
    delete w[cfg.handoff];
    delete w[cfg.queue];
  }

  function accept(c, main) {
    seen++;
    if (seen >= cfg.total) seal();
    if (!ready || !shouldRun(c)) return;
    try {
      main(createApi(c));
    } catch (error) {
      report(c.info.name + ' failed', error);
    }
  }

  var queued = w[cfg.queue];
  define(w, cfg.handoff, { value: accept, configurable: true });
  if (queued) {
    for (var i = 0; i < queued.length; i++) accept(queued[i][0], queued[i][1]);
  }
  if (seen >= cfg.total) seal();
})

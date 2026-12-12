var params = new URLSearchParams(location.search);
var CFG = {
  style: params.get('style'),
  lat: parseFloat(params.get('lat')),
  lng: parseFloat(params.get('lng')),
  zoom: parseFloat(params.get('zoom')),
  lang: params.get('lang') || 'en',
  debug: params.get('debug') === '1'
};
var dbg = document.getElementById('dbg');

if (CFG.debug) document.body.classList.add('debug');

function log(t) {
  if (dbg) {
    dbg.textContent += '\n' + t;
    dbg.scrollTop = dbg.scrollHeight;
  }
  try { Android.log(t); } catch (e) {}
}
window.onerror = function (m) { log('ERROR: ' + m); };

var starsEl = document.getElementById('stars');

function mulberry32(a) {
  return function () {
    a |= 0; a = (a + 0x6D2B79F5) | 0;
    var t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

function drawStars() {
  var w = window.innerWidth, h = window.innerHeight;
  var dpr = Math.min(window.devicePixelRatio || 1, 2);
  starsEl.width = w * dpr;
  starsEl.height = h * dpr;
  starsEl.style.width = w + 'px';
  starsEl.style.height = h + 'px';
  var ctx = starsEl.getContext('2d');
  ctx.scale(dpr, dpr);

  var g = ctx.createRadialGradient(w / 2, h / 2, 0, w / 2, h / 2, Math.max(w, h) * 0.75);
  g.addColorStop(0, '#0b1230');
  g.addColorStop(1, '#03040a');
  ctx.fillStyle = g;
  ctx.fillRect(0, 0, w, h);

  var rnd = mulberry32(20260101);
  var tints = ['255,255,255', '200,215,255', '255,240,215'];
  for (var i = 0; i < 260; i++) {
    var x = rnd() * w, y = rnd() * h;
    var big = rnd();
    var r = big > 0.97 ? 1.5 : big > 0.85 ? 1.0 : 0.6;
    var a = 0.35 + rnd() * 0.65;
    var tint = tints[Math.floor(rnd() * tints.length)];
    ctx.beginPath();
    ctx.arc(x, y, r, 0, Math.PI * 2);
    ctx.fillStyle = 'rgba(' + tint + ',' + a.toFixed(2) + ')';
    ctx.fill();
  }
}

var mapEl = document.getElementById('mapContainer');

function fitMap() {
  mapEl.style.width = window.innerWidth + 'px';
  mapEl.style.height = window.innerHeight + 'px';
  if (window.map && window.map.resize) window.map.resize();
}

function fitAll() { drawStars(); fitMap(); }

fitAll();
window.addEventListener('resize', fitAll);

function languageExpr(lang) {
  return ['coalesce', ['get', 'name:' + lang], ['get', 'name']];
}

function isNameLayer(l) {
  if (l.type !== 'symbol' || !l.layout || !l.layout['text-field']) return false;
  var s = JSON.stringify(l.layout['text-field']);
  return s.indexOf('name') >= 0 && !/\bele\b/.test(s);
}

window.applyLanguage = function (lang) {
  if (!window.map) return;
  var expr = languageExpr(lang);
  map.getStyle().layers.forEach(function (l) {
    if (isNameLayer(l)) map.setLayoutProperty(l.id, 'text-field', expr);
  });
};

var destinationMarker = null;

var DESTINATION_ZOOM = 10;

function flyToDestination(lng, lat, zoom) {
  if (!window.map) return;
  window.map.flyTo({
    center: [lng, lat],
    zoom: (typeof zoom === 'number') ? zoom : DESTINATION_ZOOM,
    essential: true
  });
}

window.showDestination = function (lat, lng, zoom) {
  if (!window.map) return;
  if (!destinationMarker) destinationMarker = new maplibregl.Marker({ color: '#E53935' });
  destinationMarker.setLngLat([lng, lat]).addTo(window.map);
  flyToDestination(lng, lat, zoom);
};

var visitedMarkers = null;
var pendingVisited = null;

window.setVisitedMarkers = function (items) {
  if (visitedMarkers) visitedMarkers.setData(items);
  else pendingVisited = items;
};

function setupVisitedMarkers() {
  visitedMarkers = KupeMarkers.attach(window.map, {
    clusterMaxZoom: DESTINATION_ZOOM - 1,
    log: log,
    onMarkerClick: function (id) {
      try { Android.onMarkerClick(id); } catch (e) { log('onMarkerClick: ' + e.message); }
    }
  });
  if (pendingVisited) {
    visitedMarkers.setData(pendingVisited);
    pendingVisited = null;
  }
}

window.clearDestination = function () {
  if (destinationMarker) destinationMarker.remove();
};

function prepareStyle(style, lang) {
  var expr = languageExpr(lang);
  style.projection = { type: 'globe' };

  style.layers.forEach(function (l) {
    if (isNameLayer(l)) l.layout['text-field'] = expr;
  });
  return style;
}

var FALLBACK_OCEAN = '#9ec9ea';

function loadJson(url) {
  return fetch(url).then(function (r) {
    if (!r.ok) throw new Error(url + ' ' + r.status);
    return r.json();
  });
}

function addFallback(style, land) {
  var bg = style.layers[0];
  if (!bg || bg.type !== 'background') return null;
  var orig = bg.paint && bg.paint['background-color'];
  bg.paint = bg.paint || {};
  bg.paint['background-color'] = FALLBACK_OCEAN;
  style.sources.kupeFallback = { type: 'geojson', data: land };
  style.layers.splice(1, 0, {
    id: 'kupe-fallback-land',
    type: 'fill',
    source: 'kupeFallback',
    paint: {
      'fill-color': typeof orig === 'string' ? orig : '#f8f4f0',
      'fill-antialias': false
    }
  });
  return { bgId: bg.id, orig: orig };
}

function removeFallback(fb) {
  if (!fb || !map.getLayer('kupe-fallback-land')) return;
  map.removeLayer('kupe-fallback-land');
  map.removeSource('kupeFallback');
  map.setPaintProperty(fb.bgId, 'background-color', fb.orig === undefined ? null : fb.orig);
}

function startMap(style, fb) {
  try {
    var cores = navigator.hardwareConcurrency || 4;
    maplibregl.setWorkerCount(Math.max(2, Math.min(4, Math.floor(cores / 2))));
    log('workers=' + maplibregl.getWorkerCount() + ' cores=' + cores);

    window.map = new maplibregl.Map({
      container: 'mapContainer',
      style: style,
      center: [CFG.lng, CFG.lat],
      zoom: CFG.zoom,
      pixelRatio: Math.min(window.devicePixelRatio || 1, 2),
      fadeDuration: 0,
      maxTileCacheZoomLevels: 8,
      refreshExpiredTiles: false,
      validateStyle: false,
      attributionControl: { compact: true }
    });

    var t0 = performance.now();
    var pending = {};
    map.on('dataloading', function (e) {
      if (e.dataType === 'source' && e.tile) {
        pending[e.tile.tileID.key] = performance.now();
      }
    });
    map.on('data', function (e) {
      if (e.dataType === 'source' && e.tile && pending[e.tile.tileID.key]) {
        var c = e.tile.tileID.canonical;
        log('tile ' + c.z + '/' + c.x + '/' + c.y + ' ' +
            Math.round(performance.now() - pending[e.tile.tileID.key]) + 'ms');
        delete pending[e.tile.tileID.key];
      }
    });
    map.once('idle', function () { removeFallback(fb); });

    map.on('style.load', function () {
      if (map.getProjection().type !== 'globe') map.setProjection({ type: 'globe' });
    });

    setupVisitedMarkers();

    map.once('load', function () {
      fitMap();
      Android.onMapReady();
    });

    map.on('error', function (e) {
      log('map error: ' + (e.error ? e.error.message : JSON.stringify(e)));
    });
  } catch (e) {
    log('EXCEPCION: ' + e.message);
  }
}

Promise.all([
  loadJson(CFG.style),
  loadJson('land.geojson').catch(function () { return null; })
])
  .then(function (r) {
    var style = prepareStyle(r[0], CFG.lang);
    var fb = r[1] ? addFallback(style, r[1]) : null;
    startMap(style, fb);
  })
  .catch(function (e) {
    log('style fetch falló, usando URL: ' + e.message);
    startMap(CFG.style, null);
  });
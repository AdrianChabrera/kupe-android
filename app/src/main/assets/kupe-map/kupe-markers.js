(function (global) {
  var SOURCE = 'kupe-visited';
  var L_CLUSTER = 'kupe-visited-clusters';
  var L_COUNT = 'kupe-visited-count';
  var L_POINT = 'kupe-visited-point';
  var L_CLUSTER_UPCOMING = 'kupe-upcoming-clusters';
  var L_POINT_UPCOMING = 'kupe-upcoming-point';
  var RING_PREFIX = 'kupe-upcoming-ring-';
  var POINT_RADIUS = 11;
  var CLUSTER_RADII = [16, 20, 25];

  var FILL = '#FF6F6F';
  var STROKE = '#FFFFFF';
  var TEXT = '#FFFFFF';
  var UPCOMING_FILL = 'rgba(255, 111, 111, 0.18)';
  var UPCOMING_TEXT = '#D94A4A';
  var DEFAULT_FONT = ['Noto Sans Regular'];
  var EXPRESSION_OPS = ['literal', 'get', 'concat', 'case', 'step', 'interpolate', 'match'];

  function emptyCollection() {
    return { type: 'FeatureCollection', features: [] };
  }

  function toFeatureCollection(items) {
    var fc = emptyCollection();
    (items || []).forEach(function (it) {
      if (!it || typeof it.lat !== 'number' || typeof it.lng !== 'number') return;
      fc.features.push({
        type: 'Feature',
        properties: { id: String(it.id), visited: it.upcoming ? 0 : 1 },
        geometry: { type: 'Point', coordinates: [it.lng, it.lat] }
      });
    });
    return fc;
  }

  function drawRing(radius) {
    var ratio = 2;
    var size = (radius + 4) * 2;
    var canvas = document.createElement('canvas');
    canvas.width = canvas.height = size * ratio;
    var ctx = canvas.getContext('2d');
    ctx.scale(ratio, ratio);
    var c = size / 2;
    ctx.beginPath();
    ctx.arc(c, c, radius, 0, Math.PI * 2);
    ctx.fillStyle = UPCOMING_FILL;
    ctx.fill();
    var circumference = 2 * Math.PI * radius;
    var period = circumference / Math.max(6, Math.round(circumference / 7));
    ctx.setLineDash([period * 0.55, period * 0.45]);
    ctx.lineCap = 'round';
    ctx.lineWidth = 2;
    ctx.strokeStyle = FILL;
    ctx.stroke();
    return ctx.getImageData(0, 0, size * ratio, size * ratio);
  }

  function ensureRingImages(map) {
    [POINT_RADIUS].concat(CLUSTER_RADII).forEach(function (r) {
      var id = RING_PREFIX + r;
      if (!map.hasImage(id)) map.addImage(id, drawRing(r), { pixelRatio: 2 });
    });
  }

  function pickFont(map) {
    try {
      var layers = map.getStyle().layers;
      for (var i = 0; i < layers.length; i++) {
        var l = layers[i];
        var f = l.type === 'symbol' && l.layout && l.layout['text-font'];
        if (Array.isArray(f) && f.length > 0 &&
            f.every(function (x) { return typeof x === 'string'; }) &&
            EXPRESSION_OPS.indexOf(f[0]) < 0) {
          return f;
        }
      }
    } catch (e) {}
    return DEFAULT_FONT;
  }

  function attach(map, opts) {
    opts = opts || {};
    var data = emptyCollection();

    function install() {
      if (!map.getSource(SOURCE)) {
        map.addSource(SOURCE, {
          type: 'geojson',
          data: data,
          cluster: true,
          clusterRadius: 50,
          clusterMaxZoom: opts.clusterMaxZoom,
          clusterProperties: { visitedCount: ['+', ['get', 'visited']] }
        });
      }

      ensureRingImages(map);

      if (!map.getLayer(L_CLUSTER)) {
        map.addLayer({
          id: L_CLUSTER,
          type: 'circle',
          source: SOURCE,
          filter: ['all', ['has', 'point_count'], ['>', ['get', 'visitedCount'], 0]],
          paint: {
            'circle-color': FILL,
            'circle-stroke-color': STROKE,
            'circle-stroke-width': 2,
            'circle-radius': ['step', ['get', 'point_count'],
              CLUSTER_RADII[0], 10, CLUSTER_RADII[1], 50, CLUSTER_RADII[2]]
          }
        });
      }

      if (!map.getLayer(L_CLUSTER_UPCOMING)) {
        map.addLayer({
          id: L_CLUSTER_UPCOMING,
          type: 'symbol',
          source: SOURCE,
          filter: ['all', ['has', 'point_count'], ['==', ['get', 'visitedCount'], 0]],
          layout: {
            'icon-image': ['step', ['get', 'point_count'],
              RING_PREFIX + CLUSTER_RADII[0], 10, RING_PREFIX + CLUSTER_RADII[1],
              50, RING_PREFIX + CLUSTER_RADII[2]],
            'icon-allow-overlap': true,
            'icon-ignore-placement': true
          }
        });
      }

      if (!map.getLayer(L_COUNT)) {
        map.addLayer({
          id: L_COUNT,
          type: 'symbol',
          source: SOURCE,
          filter: ['has', 'point_count'],
          layout: {
            'text-field': ['get', 'point_count_abbreviated'],
            'text-font': pickFont(map),
            'text-size': 13,
            'text-allow-overlap': true,
            'text-ignore-placement': true
          },
          paint: {
            'text-color': ['case', ['==', ['get', 'visitedCount'], 0], UPCOMING_TEXT, TEXT]
          }
        });
      }

      if (!map.getLayer(L_POINT)) {
        map.addLayer({
          id: L_POINT,
          type: 'circle',
          source: SOURCE,
          filter: ['all', ['!', ['has', 'point_count']], ['==', ['get', 'visited'], 1]],
          paint: {
            'circle-color': FILL,
            'circle-stroke-color': STROKE,
            'circle-stroke-width': 2,
            'circle-radius': POINT_RADIUS
          }
        });
      }

      if (!map.getLayer(L_POINT_UPCOMING)) {
        map.addLayer({
          id: L_POINT_UPCOMING,
          type: 'symbol',
          source: SOURCE,
          filter: ['all', ['!', ['has', 'point_count']], ['==', ['get', 'visited'], 0]],
          layout: {
            'icon-image': RING_PREFIX + POINT_RADIUS,
            'icon-allow-overlap': true,
            'icon-ignore-placement': true
          }
        });
      }
    }

    function safeInstall() {
      try { install(); } catch (e) { if (opts.log) opts.log('markers install: ' + e.message); }
    }

    [L_POINT, L_POINT_UPCOMING].forEach(function (layer) {
      map.on('click', layer, function (e) {
        var f = e.features && e.features[0];
        if (!f || !opts.onMarkerClick) return;
        opts.onMarkerClick(f.properties.id);
      });
    });

    map.on('style.load', safeInstall);
    if (map.isStyleLoaded()) safeInstall();

    return {
      setData: function (items) {
        data = toFeatureCollection(items);
        var src = map.getSource(SOURCE);
        if (src) src.setData(data);
        else safeInstall();
      }
    };
  }

  global.KupeMarkers = { attach: attach };
})(window);
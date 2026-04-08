jQuery.extend({
	 htmlDecode: function (str) {
	        return $('<span>').html(str).text();
	 },
    len: function (str, length) {
        str = $.removeHtmlTag(str);
        if (str && str.length > length) {
            str = str.substring(0, length) + "...";
        }
        return str;
    },
    removeHtmlTag: function (html) {
        return $('<p>'+html+'</p>').text();
    }
});
package com.logituit.logix.playerkmp.util

/**
 * Constants used throughout the application.
 * Centralizes all hardcoded strings to improve maintainability.
 */
object Constants {

    const val READ_LOCAL_JSON: Boolean = false

    //const val PREORLL_PREFETCH_AD_TAG = "https://pubads.g.doubleclick.net/gampad/ads?slotname=%2F423477888%2FSonyLiv%2FSonyLiv_Pre-Roll_Desktop&sz=640x480%7C1x1&ciu_szs=728x90%2C320x50&cust_params=age%3D0-17%26gen%3Dnull%26ust%3Dnull%26lng%3Dnull%26pt%3Dweb%26spty%3Dfree%26userType%3DA%26skuFamily%3Dnull%26app_ver%3D3.6.19%26id%3D319497cacd334e06bda7a213a5491b48-1740502529047%26Is_lat%3D0%26gId%3D%26sonyppid%3D319497cacd334e06bda7a213a5491b48-1740502529047&url=https%3A%2F%2Fwww.sonyliv.com%2Fshows%2Ftenali-rama-1700000003%2Fthe-missing-bridegroom-1000028515%3Fwatch%3Dtrue&unviewed_position_start=1&output=xml_vast4&env=vp&gdfp_req=1&ad_rule=0&video_url_to_fetch=http%3A%2F%2Fwww.sonyliv.com%2Fdetails%2FEPISODE%2F1000028515%2FTenali_Rama&cue=&useragent=&vad_type=linear&vpos=preroll&pod=1&mridx=1&rmridx=4&pmnd=0&pmxd=10000&pmad=1&max_ad_duration=10000&vrid=1294482&ppid=&cookie_enabled=&correlator="
    const val PREORLL_PREFETCH_AD_TAG = "https://pubads.g.doubleclick.net/gampad/ads?iu=/21775744923/external/single_ad_samples&sz=640x480&cust_params=sample_ct%3Dlinear&ciu_szs=728x90&gdfp_req=1&output=vast&unviewed_position_start=1&env=vp&correlator="

    /* Only midroll adtag which is set when preroll prefetch is enable to avoid 2 prerolls to be played */
    const val MIDROLL_AD_TAG = "https://pubads.g.doubleclick.net/gampad/ads?iu=/21775744/external/vmap_skip_ad_samples&sz=640x480&cust_params=sample_ar%3Dmidskiponly&ciu_szs=728x90&gdfp_req=1&ad_rule=1&output=vmap&unviewed_position_start=1&env=vp&cmsid=496&vid=short_onecue&correlator="

    const val PRE_MID_POSTROLL_AD_TAG = "https://pubads.g.doubleclick.net/gampad/ads?iu=/21775744923/external/vmap_ad_samples&sz=640x480&cust_params=sample_ar%3Dpreonly&ciu_szs=728x90&gdfp_req=1&ad_rule=1&output=vmap&unviewed_position_start=1&env=vp&correlator="
    //const val PRE_MID_POSTROLL_AD_TAG = "https://pubads.g.doubleclick.net/gampad/ads?slotname=%2F423477888%2FSonyLiv%2FSonyLiv_Pre-Roll_Desktop&sz=640x480%7C1x1&ciu_szs=728x90%2C320x50&cust_params=age%3D0-17%26gen%3Dnull%26ust%3Dnull%26lng%3Dnull%26pt%3Dweb%26spty%3Dfree%26userType%3DA%26skuFamily%3Dnull%26app_ver%3D3.6.19%26id%3D319497cacd334e06bda7a213a5491b48-1740502529047%26Is_lat%3D0%26gId%3D%26sonyppid%3D319497cacd334e06bda7a213a5491b48-1740502529047&url=https%3A%2F%2Fwww.sonyliv.com%2Fshows%2Ftenali-rama-1700000003%2Fthe-missing-bridegroom-1000028515%3Fwatch%3Dtrue&unviewed_position_start=1&output=xml_vast4&env=vp&gdfp_req=1&ad_rule=0&video_url_to_fetch=http%3A%2F%2Fwww.sonyliv.com%2Fdetails%2FEPISODE%2F1000028515%2FTenali_Rama&cue=&useragent=&vad_type=linear&vpos=preroll&pod=1&mridx=1&rmridx=4&pmnd=0&pmxd=15000&pmad=1&max_ad_duration=15000&vrid=1294482&ppid=&cookie_enabled=&correlator="

    /* Enable/disable miniplayer */
    const val IS_MINI_PLAYER_ENABLED: Boolean = true
    /* Enable/disable preroll prefetch */
    const val IS_PREROLL_PREFETCH_ENABLED: Boolean = true
    const val MOBILE = "mobile"
    const val TABLET = "tablet"

    /* Incase we want to simulate with and without preroll prefetch in same bld,
     * provide a contentid for which preroll prefetch logic will be skipped.
     */
    val CONTENT_IDS_TO_DISABLE_PREROLL_PREFETCH = arrayOf("xwIpzf6rBN")
    /* Ids to completely remove ads*/
    val CONTENT_IDS_TO_DISABLE_ADS_COMPLETELY = arrayOf("pwfn2szR7S","VCbC6Zje8b"
        ,"pT3lkwkH7L","cXHhJSulrY","zvwSJaKzE6")
    /* IDs to enable multicam*/
    val CONTENT_IDS_FOR_MULTICAM = arrayOf("pT3lkwkH7L","cXHhJSulrY","zvwSJaKzE6")
    /**
     * API related constants
     */
    object Api {
        // Prod Base URL
        const val BASE_URL = "http://LogixCmsProd-2099249738.ap-south-1.elb.amazonaws.com:7040"
        // Dev Base URL
        //const val BASE_URL = "http://LogixCmsDev-926923644.ap-south-1.elb.amazonaws.com:7040"
        const val CONFIGURATION_ENDPOINT = "/user/v1/configuration"
        const val MENU_API_ENDPOINT = "/user/v1/menu"
        const val MOBILE_HOME_API_ENDPOINT = "/user/v1/carousels/"
        const val MOBILE_SPORTS_ENDPOINT = "/user/v1/carousels/mobile-sports"
        const val MOBILE_MORE_ENDPOINT = "/user/v1/carousels/mobile-shows"
        const val PLAYER_DETAIL_PAGE_API_ENDPOINT = "/user/v1/detail"
        const val PLAYBACK_DETAIL_PAGE_URL_API_ENDPOINT = "/user/v1/videourl"
        const val CONTENT_API_ENDPOINT = "/user/v1/content/"

        // Query parameters
        const val PARAM_PAGE = "page"
        const val PARAM_LIMIT = "count"
        const val LIVE = "Live"
        const val VOD = "vod"
        const val COLLECTION = "collection"
        const val GO_LIVE = "Go Live"
        const val CAST = "cast"
        const val GENRE = "genre"

        // Default values pagination
        const val DEFAULT_PAGE = 1
        const val DEFAULT_LIMIT = 10
        const val DEFAULT_OFFSET = 3
        const val PORTRAIT_IMAGE_TYPE = "portrait_3x4"
        const val LANDSCAPE_IMAGE_TYPE = "landscape_16x9"
        const val SQUARE_IMAGE_TYPE = "square_1x1"
        // Default values pagination

        const val FORWARD_SLASH = "/"
        const val ANDROID_MOBILE = "android-mobile"
        const val DEVICE = "device"
        const val FROM_VERSION = "fromVersion"
        const val TO_VERSION = "toVersion"
        const val AD_VAST_RESPONSE = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<vmap:VMAP\n" +
                "\txmlns:vmap=\"http://www.iab.net/videosuite/vmap\" version=\"1.0\">\n" +
                "\t<vmap:AdBreak timeOffset=\"start\" breakType=\"linear\" breakId=\"preroll\">\n" +
                "\t\t<vmap:AdSource id=\"preroll-ads\" allowMultipleAds=\"true\" followRedirects=\"true\">\n" +
                "\t\t\t<vmap:VASTAdData>\n" +
                "\t\t\t\t<VAST\n" +
                "\t\t\t\t\txmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"vast.xsd\" version=\"4.0\">\n" +
                "\t\t\t\t\t<Ad id=\"666510595165\">\n" +
                "\t\t\t\t\t\t<InLine>\n" +
                "\t\t\t\t\t\t\t<AdSystem>AdSense</AdSystem>\n" +
                "\t\t\t\t\t\t\t<AdTitle>video</AdTitle>\n" +
                "\t\t\t\t\t\t\t<Description>\n" +
                "\t\t\t\t\t\t\t\t<![CDATA[video ad]]>\n" +
                "\t\t\t\t\t\t\t</Description>\n" +
                "\t\t\t\t\t\t\t<Advertiser>wearcomet.com</Advertiser>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">52</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">552</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">566</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">573</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">575</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">582</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">589</Category>\n" +
                "\t\t\t\t\t\t\t<Creatives>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"731849668503\" AdID=\"6bQX1F1h4dc\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<UniversalAdId idRegistry=\"googleads\" idValue=\"6bQX1F1h4dc\">6bQX1F1h4dc</UniversalAdId>\n" +
                "\t\t\t\t\t\t\t\t\t<Linear>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Duration>00:00:11</Duration>\n" +
                "\t\t\t\t\t\t\t\t\t\t<MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+22\" delivery=\"progressive\" width=\"1280\" height=\"720\" type=\"video/mp4\" bitrate=\"2000\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/adsample.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+18\" delivery=\"progressive\" width=\"640\" height=\"360\" type=\"video/mp4\" bitrate=\"400\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/adsample.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+dash\" delivery=\"progressive\" width=\"1920\" height=\"1080\" type=\"application/dash+xml\" minBitrate=\"400000\" maxBitrate=\"2000000\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/adsample.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t</MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t</Linear>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"138442828726\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Companion id=\"138442828729\" width=\"728\" height=\"90\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<StaticResource creativeType=\"image/png\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[ https://pagead2.googlesyndication.com/simgad/7802555171787573026 ]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</StaticResource>\n" +
                "\t\t\t\t\t\t\t\t\t\t</Companion>\n" +
                "\t\t\t\t\t\t\t\t\t</CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t</Creatives>\n" +
                "\t\t\t\t\t\t</InLine>\n" +
                "\t\t\t\t\t</Ad>\n" +
                "\t\t\t\t</VAST>\n" +
                "\t\t\t</vmap:VASTAdData>\n" +
                "\t\t</vmap:AdSource>\n" +
                "\t</vmap:AdBreak>\n" +
                "\t<vmap:AdBreak timeOffset=\"00:00:10\" breakType=\"linear\" breakId=\"midroll-1\">\n" +
                "\t\t<vmap:AdSource id=\"preroll-ads\" allowMultipleAds=\"true\" followRedirects=\"true\">\n" +
                "\t\t\t<vmap:VASTAdData>\n" +
                "\t\t\t\t<VAST\n" +
                "\t\t\t\t\txmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"vast.xsd\" version=\"4.0\">\n" +
                "\t\t\t\t\t<Ad id=\"666510595165\">\n" +
                "\t\t\t\t\t\t<InLine>\n" +
                "\t\t\t\t\t\t\t<AdSystem>AdSense</AdSystem>\n" +
                "\t\t\t\t\t\t\t<AdTitle>video</AdTitle>\n" +
                "\t\t\t\t\t\t\t<Description>\n" +
                "\t\t\t\t\t\t\t\t<![CDATA[video ad]]>\n" +
                "\t\t\t\t\t\t\t</Description>\n" +
                "\t\t\t\t\t\t\t<Advertiser>wearcomet.com</Advertiser>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">52</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">552</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">566</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">573</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">575</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">582</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">589</Category>\n" +
                "\t\t\t\t\t\t\t<Creatives>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"731849668503\" AdID=\"6bQX1F1h4dc\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<UniversalAdId idRegistry=\"googleads\" idValue=\"6bQX1F1h4dc\">6bQX1F1h4dc</UniversalAdId>\n" +
                "\t\t\t\t\t\t\t\t\t<Linear>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Duration>00:00:11</Duration>\n" +
                "\t\t\t\t\t\t\t\t\t\t<MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+22\" delivery=\"progressive\" width=\"1280\" height=\"720\" type=\"video/mp4\" bitrate=\"2000\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/adsample.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+18\" delivery=\"progressive\" width=\"640\" height=\"360\" type=\"video/mp4\" bitrate=\"400\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/adsample.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+dash\" delivery=\"progressive\" width=\"1920\" height=\"1080\" type=\"application/dash+xml\" minBitrate=\"400000\" maxBitrate=\"2000000\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/adsample.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t</MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t</Linear>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"138442828726\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Companion id=\"138442828729\" width=\"728\" height=\"90\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<StaticResource creativeType=\"image/png\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[ https://pagead2.googlesyndication.com/simgad/7802555171787573026 ]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</StaticResource>\n" +
                "\t\t\t\t\t\t\t\t\t\t</Companion>\n" +
                "\t\t\t\t\t\t\t\t\t</CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t</Creatives>\n" +
                "\t\t\t\t\t\t</InLine>\n" +
                "\t\t\t\t\t</Ad>\n" +
                "\t\t\t\t</VAST>\n" +
                "\t\t\t</vmap:VASTAdData>\n" +
                "\t\t</vmap:AdSource>\n" +
                "\t</vmap:AdBreak>\n" +
                "</vmap:VMAP>"
        const val AD_VAST_RESPONSE2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<vmap:VMAP\n" +
                "\txmlns:vmap=\"http://www.iab.net/videosuite/vmap\" version=\"1.0\">\n" +
                "\t<vmap:AdBreak timeOffset=\"start\" breakType=\"linear\" breakId=\"preroll\">\n" +
                "\t\t<vmap:AdSource id=\"preroll-ads\" allowMultipleAds=\"true\" followRedirects=\"true\">\n" +
                "\t\t\t<vmap:VASTAdData>\n" +
                "\t\t\t\t<VAST\n" +
                "\t\t\t\t\txmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"vast.xsd\" version=\"4.0\">\n" +
                "\t\t\t\t\t<Ad id=\"666510595165\">\n" +
                "\t\t\t\t\t\t<InLine>\n" +
                "\t\t\t\t\t\t\t<AdSystem>AdSense</AdSystem>\n" +
                "\t\t\t\t\t\t\t<AdTitle>video</AdTitle>\n" +
                "\t\t\t\t\t\t\t<Description>\n" +
                "\t\t\t\t\t\t\t\t<![CDATA[video ad]]>\n" +
                "\t\t\t\t\t\t\t</Description>\n" +
                "\t\t\t\t\t\t\t<Advertiser>wearcomet.com</Advertiser>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">52</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">552</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">566</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">573</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">575</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">582</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">589</Category>\n" +
                "\t\t\t\t\t\t\t<Creatives>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"731849668503\" AdID=\"6bQX1F1h4dc\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<UniversalAdId idRegistry=\"googleads\" idValue=\"6bQX1F1h4dc\">6bQX1F1h4dc</UniversalAdId>\n" +
                "\t\t\t\t\t\t\t\t\t<Linear>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Duration>00:00:11</Duration>\n" +
                "\t\t\t\t\t\t\t\t\t\t<MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+22\" delivery=\"progressive\" width=\"1280\" height=\"720\" type=\"video/mp4\" bitrate=\"2000\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/lenovoad.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+18\" delivery=\"progressive\" width=\"640\" height=\"360\" type=\"video/mp4\" bitrate=\"400\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/lenovoad.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+dash\" delivery=\"progressive\" width=\"1920\" height=\"1080\" type=\"application/dash+xml\" minBitrate=\"400000\" maxBitrate=\"2000000\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/lenovoad.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t</MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t</Linear>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"138442828726\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Companion id=\"138442828729\" width=\"728\" height=\"90\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<StaticResource creativeType=\"image/png\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[ https://pagead2.googlesyndication.com/simgad/7802555171787573026 ]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</StaticResource>\n" +
                "\t\t\t\t\t\t\t\t\t\t</Companion>\n" +
                "\t\t\t\t\t\t\t\t\t</CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t</Creatives>\n" +
                "\t\t\t\t\t\t</InLine>\n" +
                "\t\t\t\t\t</Ad>\n" +
                "\t\t\t\t</VAST>\n" +
                "\t\t\t</vmap:VASTAdData>\n" +
                "\t\t</vmap:AdSource>\n" +
                "\t</vmap:AdBreak>\n" +
                "\t<vmap:AdBreak timeOffset=\"00:00:10\" breakType=\"linear\" breakId=\"midroll-1\">\n" +
                "\t\t<vmap:AdSource id=\"preroll-ads\" allowMultipleAds=\"true\" followRedirects=\"true\">\n" +
                "\t\t\t<vmap:VASTAdData>\n" +
                "\t\t\t\t<VAST\n" +
                "\t\t\t\t\txmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"vast.xsd\" version=\"4.0\">\n" +
                "\t\t\t\t\t<Ad id=\"666510595165\">\n" +
                "\t\t\t\t\t\t<InLine>\n" +
                "\t\t\t\t\t\t\t<AdSystem>AdSense</AdSystem>\n" +
                "\t\t\t\t\t\t\t<AdTitle>video</AdTitle>\n" +
                "\t\t\t\t\t\t\t<Description>\n" +
                "\t\t\t\t\t\t\t\t<![CDATA[video ad]]>\n" +
                "\t\t\t\t\t\t\t</Description>\n" +
                "\t\t\t\t\t\t\t<Advertiser>wearcomet.com</Advertiser>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">52</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">552</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">566</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">573</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">575</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">582</Category>\n" +
                "\t\t\t\t\t\t\t<Category authority=\"iabtechlab.com\">589</Category>\n" +
                "\t\t\t\t\t\t\t<Creatives>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"731849668503\" AdID=\"6bQX1F1h4dc\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<UniversalAdId idRegistry=\"googleads\" idValue=\"6bQX1F1h4dc\">6bQX1F1h4dc</UniversalAdId>\n" +
                "\t\t\t\t\t\t\t\t\t<Linear>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Duration>00:00:11</Duration>\n" +
                "\t\t\t\t\t\t\t\t\t\t<MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+22\" delivery=\"progressive\" width=\"1280\" height=\"720\" type=\"video/mp4\" bitrate=\"2000\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/denverad.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+18\" delivery=\"progressive\" width=\"640\" height=\"360\" type=\"video/mp4\" bitrate=\"400\" scalable=\"true\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/denverad.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<MediaFile id=\"6bQX1F1h4dc+dash\" delivery=\"progressive\" width=\"1920\" height=\"1080\" type=\"application/dash+xml\" minBitrate=\"400000\" maxBitrate=\"2000000\" maintainAspectRatio=\"true\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[https://logix-content.s3.ap-south-1.amazonaws.com/content/actual/4545/video/denverad.mp4]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</MediaFile>\n" +
                "\t\t\t\t\t\t\t\t\t\t</MediaFiles>\n" +
                "\t\t\t\t\t\t\t\t\t</Linear>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t\t<Creative id=\"138442828726\" sequence=\"1\">\n" +
                "\t\t\t\t\t\t\t\t\t<CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t\t\t<Companion id=\"138442828729\" width=\"728\" height=\"90\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t<StaticResource creativeType=\"image/png\">\n" +
                "\t\t\t\t\t\t\t\t\t\t\t\t<![CDATA[ https://pagead2.googlesyndication.com/simgad/7802555171787573026 ]]>\n" +
                "\t\t\t\t\t\t\t\t\t\t\t</StaticResource>\n" +
                "\t\t\t\t\t\t\t\t\t\t</Companion>\n" +
                "\t\t\t\t\t\t\t\t\t</CompanionAds>\n" +
                "\t\t\t\t\t\t\t\t</Creative>\n" +
                "\t\t\t\t\t\t\t</Creatives>\n" +
                "\t\t\t\t\t\t</InLine>\n" +
                "\t\t\t\t\t</Ad>\n" +
                "\t\t\t\t</VAST>\n" +
                "\t\t\t</vmap:VASTAdData>\n" +
                "\t\t</vmap:AdSource>\n" +
                "\t</vmap:AdBreak>\n" +
                "</vmap:VMAP>"
    }

    /**
     * Resource file paths
     */
    object Resources {
        const val CONFIGURATION_JSON = "files/configuration.json"
        const val MENU_JSON = "files/menu.json"
        const val MOBILE_HOME_JSON = "files/mobile-home.json"
        const val MOBILE_SPORTS_JSON = "files/mobile-sports.json"
        const val MOBILE_MORE_JSON = "files/mobile-more.json"
        const val MOBILE_HOME_CONTENT_JSON = "files/latest_movies.json"
        const val PLAYER_DETAIL_JSON = "files/player_details_page.json"
        const val PLAYBACK_URL_JSON = "files/player_content_url.json"
        const val PLAYBACK_VIDEO_SETTINGS_JSON =  "files/videoplayersettings.json"
    }

    /**
     * Section names from mobile-home.json
     */
    object Sections {
        const val HOLLYWOOD_MOVIES = "hollywood_movies"
        const val BOLLYWOOD_MOVIES = "bollywood_movies"
        const val CLASSIC_MOVIES = "classic_movies"
        const val AWARD_WINNING = "award-winning"
        const val LATEST_MOVIES = "latest_movies"
        const val POPULAR_SHOWS = "popular_shows"
        const val TOP_10_MOVIES = "top_10_movies"
        const val RAYAAN_COLLECTION = "rayaan_collection"
    }

    /**
     * Section JSON file paths map
     */
    val SECTION_JSON_FILES = mapOf(
        Sections.POPULAR_SHOWS to "files/popular_shows.json",
        Sections.AWARD_WINNING to "files/award-winning.json",
        Sections.HOLLYWOOD_MOVIES to "files/hollywood_movies.json",
        Sections.BOLLYWOOD_MOVIES to "files/bollywood_movies.json",
        Sections.CLASSIC_MOVIES to "files/classic_movies.json",
        Sections.LATEST_MOVIES to "files/latest_movies.json",
        Sections.TOP_10_MOVIES to "files/top_10_movies.json",
        Sections.RAYAAN_COLLECTION to "files/rayaan_collection.json"
    )

    /**
     * HTTP related constants
     */
    object Http {
        const val CONTENT_TYPE = "Content-Type"
        const val APPLICATION_JSON = "application/json"
    }

    /**
     * UI related constants
     */
    object UIConstants {
        // Labels
        const val LABEL_PAGE = "Page"
        const val LABEL_ITEMS_PER_PAGE = "Items per page"
        const val LABEL_FETCH = "Fetch"
        const val LABEL_PREVIOUS = "Previous"
        const val LABEL_NEXT = "Next"
        const val CARD_IMAGE_URL = "cardImageUrl"
        const val CONTENT_ID = "contentID"
        const val TRAY_NAME = "trayName"
        const val TITLE = "title"
        const val WELCOME_MESSAGE = "Welcome to LogixStream"
        const val KEY_MESSAGE = "Enter your secret key to continue!"
        const val TEXTFIELD_PLACEHOLDER = "XXX XXX XXX"
        const val INVALID_KEY = "Invalid key, please try again."
        const val SUCCESS_MESSAGE = "Let's get started"
        const val KEY = "111 111 111"
        const val ACCOUNT_SETTING = "Account Settings"
        const val ACCOUNT_SUBTITLE = "Subscription Details & Device Manager"
        const val DOWNLOAD = "Downloads"
        const val DOWNLOAD_SUBTITLE = "Download quality, storage & more"
        const val DOWNLOAD_OPTION1 = "Download only on Wi-Fi for this \ndevice"
        const val DOWNLOAD_OPTION2 = "Default Download Video Quality"
        const val GO = "Go"
        const val APP_LANGUAGE = "App Language"
        const val HELP_SUPPORT = "Help & Support"
        const val HELP_SUPPORT_SUBTITLE = "Help Centre"
        const val LOGOUT = "Log-Out"
        const val LOGIN = "Login"
        const val PRIVACY_POLICY = "Privacy Policy"
        const val DOT = "•"
        const val SUBSCRIBER_AGREEMENT = "Subscriber Agreement"
        const val APP_VERSION = "App Version: "
        const val EXPAND = "Expand"
        const val CLOSE = "Close"
        const val SELECTED = "Selected"
        const val DEFAULT_DOWNLOAD_TITLE = "Default Download video quality for this device"
        const val ZERO = 0
        const val ELEVEN = 11
        const val NINE = 9
const val TREADING_VIDEOS = "Trending Search in Videos"
        const val TREADING_SHOWS = "Trending Search in Shows"
        const val RESULT_VIDEOS = "Results in Videos"
        const val RESULT_SHOWS = "Results in Shows"
        const val PROFILE_ICON = "Profile Icon"
        const val USER_NAME = "Logituit"
        const val GUEST = "Guest"
        const val SEARCH_TEXTFEILD = "Search for videos & shows"
        const val BACK = "Back"
        const val LOGO = "Logo"
        const val BACK_BUTTON = "back-arrow"
        const val TOP_MENU = "top_menu"
        const val BOTTOM_MENU = "bottom-menu"
        const val SEARCH = "Search Icon"
        const val PERSON = "Person Icon"
        const val CLEAR = "Clear Icon"
        // Text templates - these are functions to create formatted strings
        fun pageOfTotal(current: Int, total: Int) = "Page $current of $total"
        fun totalItems(count: Int) = "Total items: $count"
        fun id(id: String) = "ID: $id"
        fun type(typeName: String) = "Type: $typeName"
        fun playlist(playlistName: String) = "Playlist: $playlistName"
    }

    /**
     * Error messages
     */
    object ErrorMessages {
        const val FETCH_CONFIGURATION_FAILED = "Failed to fetch configuration"
        const val FETCH_MENU_FAILED = "Failed to fetch menu"
        const val FETCH_MOBILE_HOME_FAILED = "Failed to fetch mobile home"
        const val NO_MOCK_RESPONSE = "No mock response found for"
        const val NETWORK_ERROR = "Network error occurred"
        const val PARSING_ERROR = "Error parsing response"
        const val SERVER_ERROR = "Server error occurred"
        const val UNKNOWN_ERROR = "Unknown error occurred"
        const val FETCH_PLAYER_DETAILS_FAILED = "Failed to fetch player details"
        const val FETCH_PLAYER_URL_DETAILS_FAILED = "Failed to fetch player url details"
    }

    /**
     * Nav Arguments constant list
     */
    object NavArgs {
        const val TRAY_TYPE = "trayLayout"
        const val CONTENT_TYPE = "contentType"
        const val TRAY_NAME = "trayName"
        const val CONTENT_ID = "contentId"
        const val CONTENT_TITLE = "contentTitle"
    }

    const val DUMMY_CONTENT_ID = "aaQGMuB66o"
    const val THREE_COLUMNS = 3
    const val TWO_COLUMNS = 2
    const val ASPECT_RATIO_3_4 = "3x4"
    const val ASPECT_RATIO_16_9 = "16x9"

    object SharePerformance {
        const val LOGIN_STATUS = "user_login"
        const val SETTINGS = "settings"
    }

    object Navigation {
        const val SOURCE = "source"
    }

    val AVAILABLE_DOWNLOAD_QUALITIES = listOf("Full HD 1080p", "HD 720p", "Low 480p")
    val AVAILABLE_LANGUAGES = listOf("English", "தமிழ்", "తెలుగు", "हिंदी", "മലയാളം")

    object SecondaryActions {
        const val ADD_TO_LIST = "Add to List"
        const val SHARE = "Share"
        const val RATE_US = "Rate Us"
        const val DOWNLOAD = "Download"
    }

    object Player {
        const val SEEK_VALUE_IN_SEC = 10
        const val GO_LIVE_THRESHOLD_IN_SEC = 10
        const val HIGH_VOLUME_THRESHOLD_VALUE = 0.5F
        const val CONTENT_RATING_DEFAULT_TIME_IN_MS = 6000L
        const val UP_NEXT_PROMPT_DEFAULT_TIME_IN_MS = 5000L
        const val FREE_PREVIEW_DURATION_IN_SECONDS = 10
        const val SUBTITLE_DISABLED_STATE_DISPLAY_NAME = "Off"
        const val RATED_TEXT_PREFIX = "Rated"

        const val TITLE_SETTINGS = "Settings"

        const val VIDEO_QUALITY_AUTO_MODE_ID = "auto"
        const val TAB_ID_SUBTITLES = "subtitles"
        const val TAB_ID_LANGUAGE = "language"
        const val TAB_ID_QUALITY = "quality"
        const val TAB_ID_SPEED = "speed"

        const val SELECTION_FLAG_AUTO_SELECT = 1
        const val SELECTION_FLAG_FORCED = 2
        const val SELECTION_FLAG_DEFAULT = 4
        const val SELECTION_FLAG_DEFAULT_AUTO_SELECT = 5
        const val SELECTION_FLAG_DEFAULT_AUTO_SELECT_FORCED = 7

        const val MESSAGE_FREE_PREVIEW_ENDED_ERROR = "Free preview duration ended."
        const val MESSAGE_PLAYER_ERROR = "Something went wrong.\nWe were unable to process your request."
        const val MESSAGE_NETWORK_ERROR = "Your device seems to be offline.\nPlease check your internet connection."
        const val MESSAGE_SERVER_ERROR = "Service currently unavailable. We apologize for the inconvenience. Please try again later."
        const val MESSAGE_GEO_BLOCK_ERROR = "Access denied due to geographical restrictions.\nApologies, this service is not available in your location."
    }

    object SecondaryActionsClickMessage {
        const val SHARE_MESSAGE = "Enjoy Free content on LogixPlayer. Click "
    }
}

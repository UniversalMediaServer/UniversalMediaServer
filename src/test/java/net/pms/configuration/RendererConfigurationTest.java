/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is a free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; version 2 of the License only.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 51
 * Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package net.pms.configuration;

import java.util.Locale;
import net.pms.PMS;
import net.pms.TestHelper;
import net.pms.util.SortedHeaderMap;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test the RendererConfiguration class
 */
public class RendererConfigurationTest {
	UmsConfiguration prevConf;

	@BeforeAll
	public static void setUpClass() {
		PMS.configureJNA();
	}

	@BeforeEach
	public void setUp() {
		TestHelper.setLoggingOff();

		// Set locale to EN to ignore translations for renderers
		Locale.setDefault(Locale.ENGLISH);
		PMS.setLocale(Locale.ENGLISH);
		prevConf = PMS.getConfiguration();
	}

	@AfterEach
	public void tearDown() {
		PMS.setConfiguration(prevConf);
	}

	/**
	 * Test the RendererConfiguration class and the consistency of the renderer
	 * .conf files it reads. This is done by feeding it known headers and
	 * checking whether it recognizes the correct renderer.
	 * @throws ConfigurationException
	 * @throws InterruptedException
	 */
	@Test
	public void testKnownHeaders() throws ConfigurationException, InterruptedException {
		UmsConfiguration pmsConf = new UmsConfiguration(false);

		// Initialize the RendererConfiguration
		PMS.setConfiguration(pmsConf);
		RendererConfigurations.loadRendererConfigurations();

		// Cases that are too generic should not match anything
		testHeaders(
			null,
			"User-Agent: Microsoft-Windows/6.2 UPnP/1.0 Microsoft-DLNA DLNADOC/1.50",
			"User-Agent: UPnP/1.0 DLNADOC/1.50",
			"User-Agent: Unknown Renderer",
			"X-Unknown-Header: Unknown Content"
		);

		// Known headers
		testHeaders(
			"AirPlayer",
			"User-Agent: AirPlayer/1.0.09 CFNetwork/485.13.9 Darwin/11.0.0",
			"User-Agent: Lavf52.54.0",
			"User-Agent: VLC%20for%20iOS/22 CFNetwork/711.5.6 Darwin/14.0.0"
		);

		testHeaders(
			"Apple iPad / iPhone",
			"User-Agent: 8player lite 2.2.3 (iPad; iPhone OS 5.0.1; nl_NL)",
			"User-Agent: yxplayer2%20lite/1.2.7 CFNetwork/485.13.9 Darwin/11.0.0",
			"User-Agent: MPlayer 1.0rc4-4.2.1",
			"User-Agent: NSPlayer/4.1.0.3856"
		);

		testHeaders("D-Link DSM-510", "User-Agent: DLNADOC/1.50 INTEL_NMPR/2.1");

		testUPNPDetails("Denon AVR-4311CI", "manufacturer=DENON, modelName=AVR-4311");

		testUPNPDetails("Denon AVR-X4200W", "manufacturer=Denon, modelName=*AVR-X4200W");

		testHeaders("Fetch TV", "User-Agent: Takin/3.0.0 (Linux arm ; U; en), FetchTV_STB_BCM7252S/3.7.7244 (FetchTV, M616T, Wireless)");

		testHeaders("NextCP/2 Web Player", "User-Agent: next_cp_webplayer/1.0");

		testHeaders("NextCP2", "User-Agent: nextcp/2.0");

		testHeaders    ("LG Blu-ray Player (BP)", "User-Agent: LG-BP350");
		testUPNPDetails("LG Blu-ray Player (BP)", "friendlyName=LG-BP350");

		testHeaders    ("LG Blu-ray Player (BDP)", "User-Agent: LG-BDP450");
		testUPNPDetails("LG Blu-ray Player (BDP)", "friendlyName=LG-BDP450");

		testHeaders    ("LG Blu-ray Player (BP550)", "User-Agent: LG-BP550-1");
		testUPNPDetails("LG Blu-ray Player (BP550)", "friendlyName=LG-BP550-1");

		testUPNPDetails("LG EG910V", "modelDescription=webOS TV EG910V");

		testHeaders("LG LED-backlit LCD TV (2022+)", "DLNADeviceName.lge.com: %5bLG%5d%20webOS%20TV%20LQ63006LA");
		testUPNPDetails("LG LED-backlit LCD TV (2022+)", "modelNumber=32LQ63006LA");

		testUPNPDetails("LG LCD TV (2014)", "friendlyName=[TV][LG]42LB5700-ZB");

		testUPNPDetails("LG LM660", "friendlyName=[TV]42LM660S-ZA");

		testUPNPDetails("LG LS5700", "friendlyName=[TV]42LS5700-SB");

		testUPNPDetails(
			"LG NANO TV",
			// 2020 starts here
			"modelNumber=75NANO80UNA", // 75" NANO80 LG NanoCell TV with ThinQ® AI
			// 2021 starts here
			"modelNumber=55NANO756PR", // LG NanoCell NANO75 55" 4K Smart TV
			"modelNumber=55NANO776QA", // LG NanoCell TV 55 Inch NANO77 Series, Cinema Screen Design 4K Active HDR WebOS Smart AI ThinQ
			"modelNumber=65NANO75UPA", // LG NanoCell 75 Series 2021 65 inch 4K Smart UHD TV w/ AI ThinQ® (64.5” Diag)
			// 2022 starts here
			"modelNumber=65NANO75UQA" // LG 65 Inch Class NANO75 UQA series LED 4K UHD Smart webOS 22 w/ ThinQ AI TV
		);

		testUPNPDetails(
			"LG OLED",
			"modelNumber=OLED65C9PUA",
			"friendlyName=[LG] webOS TV OLED65C9PUA",
			"modelNumber=OLED55E9PUA",
			"modelNumber=OLED55C9PUA",
			"modelNumber=OLED55C9AUA",
			"modelNumber=OLED55B9PUA",
			"modelNumber=OLED55B9PUB",
			"modelNumber=OLED65E9PUA",
			"modelNumber=OLED65E9AUA",
			"modelNumber=OLED65C9PUA",
			"modelNumber=OLED65C9AUA",
			"modelNumber=OLED65B9PUA",
			"modelNumber=OLED65B9PUB",
			"modelNumber=OLED77C9PUB",
			"modelNumber=OLED77C9AUB",
			"modelNumber=OLED77B9PUA",
			"modelNumber=OLED55B9SLA",
			"friendlyName=[LG] webOS TV OLED55B9SLA"
		);

		testUPNPDetails(
			"LG OLED 2020/2021",
			"modelNumber=OLED65CX4LA",
			"modelNumber=OLED65C14LA"
		);

		testUPNPDetails(
			"LG OLED 2022",
			"modelNumber=OLED65C24LA" // LG C2 65 inch 4K Smart OLED evo TV
		);

// 		This does not match the OLED[0-9]{2} configuration for the LG 2023+ config ...
//		testUPNPDetails("LG TV 2023+", "modelNumber=UR73003LA");

		testUPNPDetails(
			"LG TV 2023+",
			// 2023 starts here
			"modelNumber=75QNED756RA", // LG QNED75 75 inch 4K Smart QNED TV
			"modelNumber=65QNED806QA", // LG QNED80 65 inch 4K Smart QNED TV
			"modelNumber=55QNED856RA", // LG QNED85 Series, 55 inch MiniLED 4K SmartTV, 2023
			"modelNumber=65UR73006LA", // LG UR73 65 inch 4K Smart UHD TV 2023
			"modelNumber=65UR7550PSC", // LG UR75 65 inch 4K HDR Smart TV (2023)
			"modelNumber=65UR8000AUA", // 65" UR8000 series LED 4K UHD TV 
			"modelNumber=65UR9000PUA", // LG 65 Inch Class UR9000 series LED 4K UHD Smart webOS 23 w/ ThinQ AI TV
			"modelDescription=LG WebOSTV DMRplus OLED65C3AUA", // LG 65 Inch Class C3 Series OLED evo 4K UHD Smart webOS 23 w/ ThinQ AI TV
			"modelNumber=OLED88Z3PSA", // LG Signature OLED 222cm (88) 8K TV (Z3), α9 AI Processor 8K Gen6, 120Hz Native Refresh Rate, 80W Audio Output
			"modelNumber=OLED97M3PUA", // LG SIGNATURE OLED M 97 Inch Class 4K Smart TV with Wireless Video & Audio Transfer
			// 2024 starts here
			"modelNumber=55QNED82T6A", // LG 139cm (55) QNED AI TV (QNED82), α5 Gen6 AI Processor 4K, 60Hz Native Refresh Rate, 20W Audio Output
			"modelNumber=55QNED83SRA", // LG 139cm (55) QNED TV (QNED83), α7 AI Processor 4K Gen6, Dolby Vision, Dolby Atmos, ALLM, 120 Hz Refresh Rate
			"modelNumber=65QNED88T6A", // LG 164cm (65) QNED AI TV (QNED88), α8 AI Processor 4K, 120Hz Native Refresh Rate, 20W Audio Output
			"modelNumber=65QNED90T6A", // LG 164cm (65) QNED MiniLED AI TV (QNED90), α8 AI Processor 4K, 120Hz Native Refresh Rate, 40W Audio Output
			"modelNumber=65QNED91T6A", // 65 Inch LG QNED MiniLED AI QNED91 4K Smart TV 2024
			"modelNumber=OLED77B46LA", // 77 Inch LG OLED AI B4 4K Smart TV 2024
			"modelNumber=55UT80506LA", // 55 Inch LG UHD AI UT80 4K Smart TV 2024
			"modelNumber=86UT81006LA", // 86 Inch LG UHD AI UT81 4K Smart TV 2024
			"modelNumber=OLED65B4PSA", // 65 inch LG OLED B4 4K Smart TV
			"modelNumber=OLED48C46LA", // 48 Inch LG OLED evo AI C4 4K Smart TV 2024
			"modelNumber=OLED65C4PSA", // 65 inch LG OLED evo C4 4K Smart TV
			"modelNumber=OLED65G4PSA", // 65 inch LG OLED evo G4 4K Smart TV
			"modelNumber=OLED65M46LA", // World’s First True Wireless TV 65 inch LG OLED evo AI M4 with 4K 144Hz Video & Audio Transfer 
			"modelNumber=55NANO80TCA" // 55 Inch LG NanoCell AI NANO80 4K Smart TV 2024
		);

		testUPNPDetails(
			"LG TV 2025+",
			// 2025 starts here
			"modelNumber=65QNED70A6A", // 65 inch LG QNED AI QNED70 4K Smart TV 2025
			"modelNumber=65QNED80A6A", // 65 inch LG QNED AI QNED80 4K Smart TV 2025
			"modelNumber=65QNED93ASA", // 65 Inch LG QNED evo AI Mini LED QNED93A 4K Smart TV
			"modelNumber=65QNED86A6A", // 65 Inch LG QNED evo AI Mini LED QNED86A 4K Smart TV
			"modelNumber=OLED77B56LA", // 77 inch LG OLED AI B5 4K Smart TV 2025
			"modelNumber=OLED42C54LA", // 42 inch LG OLED evo AI C5 4K Smart TV 2025
			"modelNumber=OLED83G56LA", // 83 inch LG OLED evo AI G5 4K Smart TV 2025
			"modelNumber=OLED65M59LA", // 65 Inch LG OLED evo AI M5 4K Smart TV with True Wireless Video & Audio Transfer
			"modelNumber=65NANO80A6A", // 65 inch LG NanoCell AI NANO80 4K Smart TV 2025
			"modelNumber=65UA8450PSA", // 65 Inch LG UHD AI UA84 4K Smart TV 2025
			"modelNumber=65UA7350PSB", // 65 Inch LG UHD AI UA73 4K Smart TV 2025
			"modelNumber=75QNED86A6A", // 75 Inch LG QNED evo AI Mini LED QNED86A 4K Smart TV
			"modelNumber=75QNED70A6A", // 75 inch LG QNED AI QNED70 4K Smart TV 2025
			"modelNumber=75QNED93ASA", // 75 Inch LG QNED evo AI Mini LED QNED93A 4K Smart TV
			"modelNumber=75QNED80A6A", // 75 inch LG QNED AI QNED80 4K Smart TV 2025
			"modelNumber=75QNED81ASA", // 75 inch LG QNED AI QNED81 4K Smart TV 2025
			"modelNumber=OLED83C56LA", // 83 inch LG OLED evo AI C5 4K Smart TV 2025
			// 2026 starts here
			"modelNumber=OLED42C64LA", // prediction
			"modelNumber=OLED83G66LA", // prediction
			"modelNumber=MRGB95", // prediction
			"modelNumber=QNED85B", // prediction
			"modelNumber=QNED86B" // prediction

		);

		testHeaders    ("LG UB820V", "User-Agent: Linux/3.0.13 UPnP/1.0 LGE_DLNA_SDK/1.6.0 [TV][LG]42UB820V-ZH/04.02.00 DLNADOC/1.50");

		testUPNPDetails("LG UH770", "friendlyName=[LG] webOS TV UH770V");

		testHeaders    ("LG WebOS TV", "User-Agent: Linux/3.10.19-32.afro.4 UPnP/1.0 LGE WebOS TV LGE_DLNA_SDK/1.6.0/04.30.13 DLNADOC/1.50");
		testUPNPDetails(
			"LG WebOS TV",
			"modelDescription=LG WebOSTV DMRplus",
			"friendlyName=LG-webOSTV",
			"friendlyName=[LG] webOS TV",
			"DLNADeviceName.lge.com=LG-webOSTV"
		);

		testUPNPDetails("Lumin", "MyDevice:LUMIN 192.168.1.15 3c494e3e-4d8b-11e1-b76c-0015e808df4b Pixel Magic Systems Ltd. DEVICENUMVER 1.0 LUMIN https://www.luminmusic.com/ https://www.luminmusic.com/");
		testUPNPDetails("Lumin U1 Mini", "MyDevice:LUMIN 192.168.1.15 3c494e3e-4d8b-11e1-b76c-0015e808df4b Pixel Magic Systems Ltd. U1MINI 1.0 LUMIN https://www.luminmusic.com/ https://www.luminmusic.com/");

		testUPNPDetails("Naim Mu-So Qb",
			"friendlyName=MyDevice, address=192.168.1.8, udn=4A9EC1C3-ED59-89BB-5530-E8C74F0B2E3A, manufacturer=Naim Audio Ltd., modelName=Mu-so Qb, modelNumber=20-004-0024, modelDescription=Naim Mu-so Qb all-in-one audio player, manufacturerURL=http://www.naimaudio.com, modelURL=https://www.naimaudio.com/mu-so");

		testUPNPDetails("Panasonic AS650", "modelNumber=TC-50AS650U");

		testUPNPDetails(
			"Panasonic DX",
			"friendlyName=55DX640_Series, address=192.168.1.7, udn=uuid:4D454930-0100-1000-8001-A81374A2AA5D, manufacturer=Panasonic, modelName=Panasonic VIErA, modelNumber=TH-55DX640Z"
		);

		testHeaders("Philips Aurea", "User-Agent: Allegro-Software-WebClient/4.61 DLNADOC/1.00");

		testHeaders("Philips PUS TV", "User-Agent: 49PUS8503/12");
		testUPNPDetails("Philips PUS TV", "friendlyName=49PUS8503/12");

		testHeaders("Philips 6500 Series TV", "User-Agent: 50PUS6523/12");
		testUPNPDetails("Philips 6500 Series TV", "friendlyName=50PUS6523/12");

		testHeaders(
			"Philips TV",
			"User-Agent: Windows2000/0.0 UPnP/1.0 PhilipsIntelSDK/1.4 DLNADOC/1.50",
			"User-Agent: Streamium/1.0"
		);

		testHeaders(
			"PlayStation 3",
			"User-Agent: PLAYSTATION 3",
			"X-AV-Client-Info: av=5.0; cn=\"Sony Computer Entertainment Inc.\"; mn=\"PLAYSTATION 3\"; mv=\"1.0\";"
		);

		testHeaders(
			"PlayStation 4",
			"User-Agent: PS4Application libhttp/1.000 (PS4) libhttp/2.51 (PlayStation 4)",
			"User-Agent: libhttp/2.51 (PlayStation 4)"
		);

		// FIXME: Actual conflict here! Popcorn Hour is returned...
		//testHeaders("Realtek", "User-Agent: POSIX UPnP/1.0 Intel MicroStack/1.0.2718, RealtekMediaCenter, DLNADOC/1.50");
		testHeaders(
			"Realtek",
			"User-Agent: RealtekVOD neon/0.27.2",
			"RealtekMediaCenter: RealtekVOD"
		);

		testHeaders(
			"Roku (DVP 10)",
			"User-Agent: Roku/DVP-10.5"
		);

		testHeaders(
			"Roku 3 (NSP 6-7)",
			"User-Agent: Roku/DVP-6.x",
			"User-Agent: Roku/DVP-7.x"
		);

		testHeaders("Roku TV", "User-Agent: Roku/5000X-7");

		testHeaders(
			"Roku TV (NSP 8)",
			"User-Agent: Roku/DVP-8.0 (308.00E04156A)",
			"User-Agent: Roku/DVP-8.1 (508.01E04018A)"
		);

		testHeaders(
			"Roku TV 4K",
			"User-Agent: Roku/6000X-7",
			"User-Agent: Roku/7000X-7",
			"User-Agent: Roku/8000X-7"
		);

		testUPNPDetails("Samsung 5300 Series", "modelName=UN32M5300");

		testHeaders(
			"Samsung C/D Series",
			"User-Agent: SEC_HHP_[HT]D5500/1.0",
			"User-Agent: SEC_HHP_[TV]UE32D5000/1.0",
			"User-Agent: SEC_HHP_[TV]PS51D6900/1.0",
			"User-Agent: DLNADOC/1.50 SEC_HHP_[TV]UE32D5000/1.0",
			"User-Agent: DLNADOC/1.50 SEC_HHP_[TV]UN55D6050/1.0"
		);

		testHeaders(
			"Samsung E+ Series",
			"User-Agent: SEC_HHP_ Family TV/1.0",
			"User-Agent: DLNADOC/1.50 SEC_HHP_ Family TV/1.0",
			"User-Agent: SEC_HHP_[TV]Samsung LED40/1.0 DLNADOC/1.50"
		);

		testUPNPDetails("Samsung EH5300", "modelName=UA32EH5300");

		testHeaders(
			"Samsung ES6100",
			"User-Agent: SEC_HHP_[TV]UN55ES6100/1.0 DLNADOC/1.50"
		);
		testUPNPDetails("Samsung ES6100", "modelName=UE46ES6100");

		testHeaders("Samsung ES8000", "User-Agent: SEC_HHP_[TV]UE46ES8000/1.0 DLNADOC/1.50");

		testHeaders("Samsung LED UHD", "USER-AGENT: DLNADOC/1.50 SEC_HHP_[TV] UE88KS9810/1.0 UPnP/1.0");
		testUPNPDetails(
			"Samsung LED UHD",
			"modelName=UA55HU7000J", // 2014 UHD (note: this string is a guess, not from logs)
			"modelName=UA55HU9000J", // 2014 UHD (note: this string is a guess, not from logs)
			"modelName=UN43JU6400F", // 2015 UHD (note: this string is a guess, not from logs)
			"modelName=UN65KS8000FXZA", // 2016 SUHD
			"modelName=UE65KS9002T", // 2016 SUHD
			"modelName=UE88KS9810", // 2016 SUHD
			"modelName=UE55MU6170U", // 2017 UHD
			"modelName=UE43RU7179UXZG" // 2019 UHD
		);

		testHeaders("Samsung SMT-G7400", "User-Agent: Linux/2.6.35 UPnP/1.0 NDS_MHF DLNADOC/1.50");

		testUPNPDetails(
			"Samsung Soundbar",
			"friendlyName=[AV] Samsung Soundbar Q90R",
			"modelDescription=Samsung SOUNDBAR DMR"
		);

		testHeaders("Samsung Soundbar MS750", "USER-AGENT: DLNADOC/1.50 SEC_HHP_[AV] Samsung Soundbar MS750/1.0 UPnP/1.0");
		testUPNPDetails("Samsung Soundbar MS750", "modelName=HW-MS750");

		testHeaders("Samsung 2018 QLED TV", "USER-AGENT: DLNADOC/1.50 SEC_HHP_[TV] Samsung Q6 Series (65)/1.0 UPnP/1.0");
		testUPNPDetails("Samsung 2018 QLED TV", "modelName=QN65Q6FNAFXZA"); // Q6F, 2018 Edge Lit Flat UHD QLED
		testUPNPDetails("Samsung 2018 QLED TV", "modelName=QE55Q7FNATXXH"); // Q7F, 2018 Edge Lit Flat UHD QLED 

		testHeaders("Samsung Q9 Series", "USER-AGENT: DLNADOC/1.50 SEC_HHP_[TV] Samsung Q9 Series (55)/1.0 UPnP/1.0");
		testUPNPDetails("Samsung Q9 Series", "modelName=QE55Q9FNA");

		testUPNPDetails(
			"Samsung UHD TV 2019+",
			"modelName=QN49Q70RAFXZA, modelDescription=Samsung TV", // 2019 starts here (R Series)
			"modelName=QN75Q90RAFXZA, modelDescription=Samsung TV",
			"modelName=QE55LS03RAUXXH, modelDescription=Samsung TV",
			"modelName=QN32LS03TBFXZA, modelDescription=Samsung TV", // 2020 starts here (T Series)
			"modelName=GQ43LS03TAUXZG, modelDescription=Samsung TV",
			"modelName=QE43LS03TAUXXH, modelDescription=Samsung TV",
			"friendlyName=[TV] Samsung 7 Series (43), manufacturer=Samsung Electronics, modelName=UN43TU700DFXZA, modelNumber=AllShare1.0, modelDescription=Samsung TV DMR, manufacturerURL=http://www.samsung.com/sec, modelURL=http://www.samsung.com/sec",
			"modelName=QA65S95BASXNZ, modelDescription=Samsung TV", // 2022 starts here (B Series)
			"modelName=QA65Q60BASXNZ, modelDescription=Samsung TV",
			"modelName=UA65BU8000SXNZ, modelDescription=Samsung TV",
			"modelName=UA65BU8500SXNZ, modelDescription=Samsung TV",
			// 2023 starts here (C Series)
			"modelName=UA65CU8500SXNZ, modelDescription=Samsung TV",
			"modelName=UA65CU7000SXNZ, modelDescription=Samsung TV",
			"modelName=UA65CU8000SXNZ, modelDescription=Samsung TV",
			"modelName=QA65S90CASXNZ, modelDescription=Samsung TV",
			"modelName=QA65Q60CASXNZ, modelDescription=Samsung TV",
			"modelName=QA65S95CASXNZ, modelDescription=Samsung TV",
			"friendlyName=Samsung Q68CA 43, manufacturer=Samsung Electronics, modelName=TQ43Q68CAUXXC, modelNumber=AllShare1.0, modelDescription=Samsung TV DMR, manufacturerURL=http://www.samsung.com/sec, modelURL=http://www.samsung.com/sec",
			// 2024 starts here (D Series)
			"modelName=UA65DU7700SXNZ, modelDescription=Samsung TV",
			"modelName=UA65DU8000SXNZ, modelDescription=Samsung TV",
			"modelName=UA65DU8500SXNZ, modelDescription=Samsung TV", // 65" Crystal UHD DU8500 4K Smart TV
			"modelName=UA98DU9000SXNZ", // 98" Crystal UHD DU9000 4K Smart TV
			"modelName=UA85DU7700SXNZ", // 85" Crystal UHD DU7700 4K Smart TV
			"modelName=UA85DU7000SXNZ", // 85" Crystal UHD DU7000 4K Smart TV
			// 2025 Crystal UHD
			"modelName=UA43UE100FSXNZ", // 43" Crystal UHD UE100F 4K Smart TV (2025)
			"modelName=UA75U8500FSXNZ", // 75" Crystal UHD U8500F 4K Smart TV (2025)
			"modelName=UA75U8000FSXNZ", // 75" Crystal UHD U8000F 4K Smart TV (2025)
			// 2026 starts here (H Series)
			"modelName=R90H", // a prediction
			"modelName=R95H", // a prediction
			"modelName=S85H", // a prediction
			"modelName=S90H", // a prediction
			"modelName=S95H", // a prediction
			"modelName=QN80H", // a prediction
			"modelName=QN990H" // a prediction
		);

		testUPNPDetails(
			"Samsung 8K TV 2019+",
			"modelName=QN75Q900RBFXZA, modelDescription=Samsung TV"
		);

		testUPNPDetails(
			"Samsung 2021 AU9/Q6/43Q7/50Q7",
			"modelName=QE85Q60AAUXXC",
			"modelName=UE75AU9005KXXC",
			"modelName=QA65Q60ABSXNZ",
			"modelName=QE50Q70AAUXXC"
		);
		testUPNPDetails(
			"Samsung 2021 AU8/AU7/BEA/32Q6",
			"modelName=UE75AU7105KXXC",
			"modelName=QN32Q60AAFXZA",
			"modelName=UA65AU7002SXNZ, modelDescription=Samsung TV",
			"modelName=LH85BEAHLGUXEN"
		);
		testUPNPDetails(
			"Samsung 2021 Q5",
			"modelName=QN32Q50AAFXZC"
		);

		testUPNPDetails(
			"Samsung 2021+ QLED TV",
			"modelName=QE50QN90AATXXC",
			"modelName=QE75Q80AATXXC",
			// 2022 starts here (B Series)
			"modelName=QA65Q70BASXNZ, modelDescription=Samsung TV",
			"modelName=QA65Q80BASXNZ, modelDescription=Samsung TV",
			"modelName=QA65QN85BASXNZ, modelDescription=Samsung TV",
			"modelName=QA65QN90BASXNZ, modelDescription=Samsung TV",
			"modelName=QA65QN95BASXNZ, modelDescription=Samsung TV",
			// 2023 starts here (C Series)
			"modelName=QA65QE1CASXNZ, modelDescription=Samsung TV",
			"modelName=QA65Q70CASXNZ, modelDescription=Samsung TV",
			"modelName=QA65Q80CASXNZ, modelDescription=Samsung TV",
			"modelName=QA65QN90CASXNZ, modelDescription=Samsung TV",
			// 2024 starts here (D Series)
			"modelName=QA85QE1DASXNZ, modelDescription=Samsung TV",  // 85" QLED QE1D 4K Smart TV
			"modelName=QA85Q70DASXNZ, modelDescription=Samsung TV",  // 85" QLED Q70D 4K Smart TV
			"modelName=QA98QN90DASXNZ, modelDescription=Samsung TV", // 98" Neo QLED 4K QN90D Smart AI TV
			// 2025 starts here (F Series)
			"modelName=QA85Q7FAASXNZ, modelDescription=Samsung TV",  // 85" QLED Q7F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA85QEF1ASXNZ, modelDescription=Samsung TV",  // 85" QLED QEF1 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA85Q8FAASXNZ, modelDescription=Samsung TV",  // 85" QLED Q8F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA75QN85FASXNZ, modelDescription=Samsung TV", // 75" Neo QLED QN85F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA55QN3EFASXNZ, modelDescription=Samsung TV", // 55" Neo QLED QN3EF 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA65QN1EFASXNZ, modelDescription=Samsung TV", // 65" Neo QLED QN1EF 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA75QN90FASXNZ, modelDescription=Samsung TV", // 75" Neo QLED QN90F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA85QN80FASXNZ, modelDescription=Samsung TV", // 85" Neo QLED QN80F 4K Samsung Vision AI Smart TV (2025) 
			"modelName=QA98QN90FASXNZ, modelDescription=Samsung TV", // 98" Neo QLED QN90F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA85QN70FASXNZ, modelDescription=Samsung TV" // 85" Neo QLED QN70F 4K Samsung Vision AI Smart TV (2025)
		);
		testUPNPDetails(
			"Samsung 2021+ NEO QLED TV 8K",
			"modelName=QE65QN900ATXXC",
			"modelName=QE85QN800ATXXC",
			// 2022 starts here (B Series)
			"modelName=QA65QN900BSXNZ, modelDescription=Samsung TV",
			"modelName=QA65QN800BSXNZ, modelDescription=Samsung TV",
			// 2024 starts here (D Series)
			"modelName=QA65QN900DSXNZ, modelDescription=Samsung TV",
			"modelName=QA75QN900DSXNZ, modelDescription=Samsung TV", // 75" Neo QLED 8K QN900D Smart AI TV
			// 2025 starts here (F Series)
			"modelName=QA98QN990FSXNZ, modelDescription=Samsung TV", // 98" Neo QLED QN990F 8K Samsung Vision AI Smart TV (2025)
			"modelName=QA75QN900FSXNZ, modelDescription=Samsung TV", // 75" Neo QLED QN900F 8K Samsung Vision AI Smart TV (2025)
			"modelName=QA100QN80FSXNZ, modelDescription=Samsung TV" // 100" Neo QLED QN80F 4K Samsung Vision AI Smart TV (2025)
		);
		testUPNPDetails(
			"Samsung OLED",
			"S95C",
			// 2024 starts here (D Series)
			"modelName=QA83S90DAEXNZ", // 83" OLED S90D 4K Smart AI TV
			// 2025 starts here (F Series)
			"modelName=QA55S95FASXNZ", // 55" OLED S95F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA83S90FAEXNZ", // 83" OLED S90F 4K Samsung Vision AI Smart TV (2025)
			"modelName=QA83S85FAEXNZ" // 83" OLED S85F 4K Samsung Vision AI Smart TV (2025)
		);

		testHeaders("Sharp Aquos", "User-Agent: DLNADOC/1.50 SHARP-AQUOS-DMP/1.1W");

		testHeaders("Showtime 3", "User-Agent: Showtime 3.0", "X-AV-Client-Info: Showtime 3.0");

		testHeaders("Showtime 4", "User-Agent: Showtime PS3 4.2");

		testHeaders("Sony Bluray UBP-X800M2", "X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"UBP-X800M2\"; mv=\"2.0\";");

		testHeaders("Sony Bravia", "X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA\"; mv=\"1.7\";");

		testHeaders("Sony Bravia EX", "X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA KDL-32CX520\"; mv=\"1.7\";");

		testHeaders("Sony Bravia HX75", "X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA KDL-55HX750\"; mv=\"1.7\";");

		testHeaders(
			"Sony Bravia W",
			"X-AV-Physical-Unit-Info: pa=\"BRAVIA KDL-48W600B\";",
			"X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA KDL-48W600B\"; mv=\"1.7\";"
		);

		testHeaders(
			"Sony Bravia XBR",
			"User-Agent: UPnP/1.0, X-AV-Physical-Unit-Info: pa=\"BRAVIA XBR-55X900A\";, X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA XBR-55X900A\"; mv=\"1.7\";",
			"User-Agent: UPnP/1.0 DLNADOC/1.50, X-AV-Physical-Unit-Info: pa=\"BRAVIA XBR-55X900A\";, X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA XBR-55X900A\"; mv=\"1.7\";",
			"User-Agent: UPnP/1.0, X-AV-Physical-Unit-Info: pa=\"BRAVIA XBR-55HX929\";, X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA XBR-55HX929\"; mv=\"1.7\";",
			"User-Agent: UPnP/1.0 DLNADOC/1.50, X-AV-Physical-Unit-Info: pa=\"BRAVIA XBR-55HX929\";, X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA XBR-55HX929\"; mv=\"1.7\";"
		);

		testUPNPDetails(
			"Sony Bravia XBR OLED",
			"modelName=XBR-65A1E"
		);

		testHeaders(
			"Sony Bravia XR",
			"X-av-client-info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA XR-55X90K\"; mv=\"3.0\";",
			"X-av-physical-unit-info: pa=\"BRAVIA XR-55X90K\";",
			"X-av-physical-unit-info: K-65XR90\";",
			"X-av-physical-unit-info: K-65XR90M2\";"
		);
		testUPNPDetails(
			"Sony Bravia XR",
			"{friendlyName=Security TV, manufacturer=Sony Corporation, modelName=XR-55X90K, manufacturerURL=http://www.sony.net/}",
			"{friendlyName=Security TV, manufacturer=Sony Corporation, modelName=K-65XR90, manufacturerURL=http://www.sony.net/}",
			"{friendlyName=Security TV, manufacturer=Sony Corporation, modelName=K-65XR90M2, manufacturerURL=http://www.sony.net/}"
		);

		testHeaders(
			"Sony X Series TV (2019 and later)",
			// 2021
			"X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA KD-50X80J\"; mv=\"3.0\";",
			// 2023
			"X-AV-Client-Info: av=5.0; cn=\"Sony Corporation\"; mn=\"BRAVIA KD-85X80L\"; mv=\"3.0\";"
		);
		testUPNPDetails(
			"Sony X Series TV (2019 and later)",
			// 2021
			"{friendlyName=Security TV, manufacturer=Sony Corporation, modelName=KD-50X80J, manufacturerURL=http://www.sony.net/}",
			// 2023
			"{friendlyName=Security TV, manufacturer=Sony Corporation, modelName=KD-85X80L, manufacturerURL=http://www.sony.net/}"
		);

		testHeaders("Sony Xperia Z/ZL/ZQ/Z1/Z2", "X-AV-Client-Info: C6603");

		// Note: This isn't the full user-agent, just a snippet to find it
		testHeaders("Telstra T-Box", "User-Agent: telstra");

		testHeaders("VideoWeb TV", "friendlyName.dlna.org: VideoWeb");

		testHeaders(
			"VLC for desktop",
			"User-Agent: 6.2.9200 2/, UPnP/1.0, Portable SDK for UPnP devices/1.6.19",
			"User-Agent: Linux/3.13.0-68-generic, UPnP/1.0, Portable SDK for UPnP devices/1.6.6",
			"User-Agent: 6.1.7601 2/Service Pack 1, UPnP/1.0, Portable SDK for UPnP devices/1.6.19 for VLC 64-bit version 2.2.4",
			"User-Agent: UPnP/1.0, Portable SDK for UPnP devices/1.14.13on windows",
			"User-Agent: VLC/3.0.19 LibVLC/3.0.19"
		);

		testHeaders(
			"VLC for iOS or macOS",
			"User-Agent: VLC%20for%20iOS/447 CFNetwork/1399 Darwin/22.1.0",
			"User-Agent: Darwin/22.1.0, UPnP/1.0, Portable SDK for UPnP devices/1.14.13",
			"User-Agent: Unspecified, UPnP/1.0, Unspecified"
		);

		testHeaders("WD TV Live", "User-Agent: INTEL_NMPR/2.1 DLNADOC/1.50 Intel MicroStack/1.0.1423");

		testHeaders(
			"XBMC",
			"User-Agent: XBMC/10.0 r35648 (Mac OS X; 11.2.0 x86_64; http://www.xbmc.org)",
			"User-Agent: Platinum/0.5.3.0, DLNADOC/1.50"
		);

		testHeaders(
			"Xbox One",
			"FriendlyName.DLNA.ORG: Xbox-SystemOS",
			"FriendlyName.DLNA.ORG: XboxOne",
			"User-Agent: NSPlayer/12.00.9600.16411 WMFSDK/12.00.9600.16411"
		);
	}

	@Test
	public void specificSonyProfilesOutrankTheirGenericMatches() throws Exception {
		PMS.setConfiguration(new UmsConfiguration(false));
		RendererConfigurations.loadRendererConfigurations();
		assertAll("Specific Sony profiles",
			() -> testUPNPDetails("Sony Bravia EX725", "BRAVIA Sony Corporation KDL-46EX725"),
			() -> testUPNPDetails("Sony Bravia NX70x", "BRAVIA KDL-46NX703 Sony Corporation"),
			() -> testUPNPDetails("BRAVIA KDL-xxNX800", "BRAVIA KDL-46NX800 Sony Corporation"),
			() -> testHeaders("Sony Bravia HX75", "X-AV-Client-Info: BRAVIA KDL-55HX753"),
			() -> testHeaders("Sony Bravia EX620", "X-AV-Client-Info: BRAVIA KDL-40EX620"),
			() -> testHeaders("Sony Bravia BX305", "X-AV-Client-Info: BRAVIA KDL-32BX305"),
			() -> testHeaders("Sony Bravia 4500", "X-AV-Client-Info: BRAVIA KDL-40W4500"),
			() -> testHeaders("Sony Bravia 5500", "X-AV-Client-Info: BRAVIA KDL-40W5500"),
			() -> testHeaders("Sony Bravia AG", "X-AV-Client-Info: BRAVIA KD-55AG9"),
			() -> testHeaders("Sony Bravia XD/XE/XF", "X-AV-Client-Info: BRAVIA KD-55XE9005"),
			() -> testUPNPDetails("Sony Bravia EX", "BRAVIA Sony KDL-40EX500"),
			() -> testUPNPDetails("Sony Bravia HX", "BRAVIA Sony KDL-46HX855"),
			() -> testHeaders("Sony Bravia", "X-AV-Client-Info: BRAVIA unknown model")
		);
	}

	/**
	 * Test recognition with a forced default renderer configured.
	 * @throws ConfigurationException
	 * @throws InterruptedException
	 */
	@Test
	public void testForcedDefault() throws ConfigurationException, InterruptedException {
		UmsConfiguration pmsConf = new UmsConfiguration(false);

		// Set default to PlayStation 3
		pmsConf.setRendererDefault("PlayStation 3");
		pmsConf.setRendererForceDefault(true);

		// Initialize the RendererConfiguration
		PMS.setConfiguration(pmsConf);
		RendererConfigurations.loadRendererConfigurations();

		// Known and unknown renderers should always return default
		testHeaders(
			"PlayStation 3",
			"User-Agent: AirPlayer/1.0.09 CFNetwork/485.13.9 Darwin/11.0.0",
			"User-Agent: Unknown Renderer",
			"X-Unknown-Header: Unknown Content"
		);
	}

	/**
	 * Test recognition with a forced bogus default renderer configured.
	 * @throws ConfigurationException
	 * @throws InterruptedException
	 */
	@Test
	public void testBogusDefault() throws ConfigurationException, InterruptedException {
		UmsConfiguration pmsConf = new UmsConfiguration(false);

		// Set default to non existent renderer
		pmsConf.setRendererDefault("Bogus Renderer");
		pmsConf.setRendererForceDefault(true);

		// Initialize the RendererConfiguration
		PMS.setConfiguration(pmsConf);
		RendererConfigurations.loadRendererConfigurations();

		// Known and unknown renderers should return "Unknown renderer"
		testHeaders(
			"UnknownRenderer",
			"User-Agent: AirPlayer/1.0.09 CFNetwork/485.13.9 Darwin/11.0.0",
			"User-Agent: Unknown Renderer",
			"X-Unknown-Header: Unknown Content"
		);
	}

	/**
	 * Test a particular set of headers to see if it returns the correct
	 * renderer. Set the correct renderer name to <code>null</code> to require
	 * that nothing matches at all.
	 *
	 * @param correctRendererName The name of the renderer.
	 * @param headerLines         One or more raw header lines.
	 */
	private static void testHeaders(String correctRendererName, String... headerLines) {
		SortedHeaderMap headers = new SortedHeaderMap();
		for (String header : headerLines) {
			headers.put(header);
		}
		RendererConfiguration rc = RendererConfigurations.getRendererConfigurationByHeaders(headers);
		if (correctRendererName != null) {
			// Headers are supposed to match a particular renderer
			assertNotNull(rc, "Recognized renderer for header \"" + headers + "\"");
			assertEquals(correctRendererName, rc.getRendererName(),
				"Expected renderer \"" + correctRendererName + "\", " +
				"instead renderer \"" + rc.getRendererName() + "\" was returned for header(s) \"" +
				headers + "\"");
		} else {
			// Headers are supposed to match no renderer at all
			assertEquals(null, rc,
				"Expected no matching renderer to be found for header(s) \"" + headers +
				"\", instead renderer \"" + (rc != null ? rc.getRendererName() : "") +
				"\" was recognized.");
		}
	}

	/**
	 * Test a UPnP string to see if it returns the correct
	 * renderer. Set the correct renderer name to <code>null</code> to require
	 * that nothing matches at all.
	 *
	 * @param correctRendererName The name of the renderer
	 * @param upnpDetails         One or more UPnP details
	 */
	private void testUPNPDetails(String correctRendererName, String ...upnpDetailsArray) {
		for (String upnpDetails : upnpDetailsArray) {
			RendererConfiguration rc = RendererConfigurations.getRendererConfigurationByUPNPDetails(upnpDetails);
			if (correctRendererName != null) {
				// Headers are supposed to match a particular renderer
				assertNotNull(rc, "Recognized renderer for upnpDetails \"" + upnpDetails + "\"");
				assertEquals(correctRendererName, rc.getRendererName(),
					"Expected renderer \"" + correctRendererName + "\", " +
					"instead renderer \"" + rc.getRendererName() + "\" was returned for upnpDetails \"" +
					upnpDetails + "\"");
			} else {
				// Headers are supposed to match no renderer at all
				assertEquals(null, rc,
					"Expected no matching renderer to be found for upnpDetails \"" + upnpDetails +
					"\", instead renderer \"" + (rc != null ? rc.getRendererName() : "") +
					"\" was recognized.");
			}
		}
	}
}

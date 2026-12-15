package com.netflix.imflibrary.validation;

import com.netflix.imflibrary.IMFErrorLogger;
import com.netflix.imflibrary.IMFErrorLoggerImpl;
import com.netflix.imflibrary.RESTfulInterfaces.IMPValidator;
import com.netflix.imflibrary.st2067_2.IMFCompositionPlaylist;
import com.netflix.imflibrary.st2067_2.CoreConstraints;
import org.testng.Assert;
import org.testng.annotations.Test;
import testUtils.TestHelper;

import java.io.IOException;
import java.nio.file.Path;

@Test(groups = "unit")
public class IMFApp2E2021ConstraintsValidatorTest
{

    @Test
    public void ValidCPL() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_b2e1ace2-9c7d-4c12-b2f7-24bde303869e.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        /* Make sure its 2020 core constraints */
        Assert.assertEquals(imfCompositionPlaylist.getCoreConstraintsSchema(), "http://www.smpte-ra.org/ns/2067-2/2020");

        /* Make sure its APP2#E Composition */
        // todo:
        //Assert.assertEquals(IMFCompositionPlaylist.getApplicationCompositionType(), ApplicationCompositionFactory.ApplicationCompositionType.APPLICATION_2E2021_COMPOSITION_TYPE);

        logger.getErrors().forEach(e -> {System.out.println(e.getErrorDescription());});
        Assert.assertEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadFrameStructure() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_b2e1ace2-9c7d-4c12-b2f7-24bde303869e-bad-frame-structure.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadCodec() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_b2e1ace2-9c7d-4c12-b2f7-24bde303869e-bad-codec.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }
    
    @Test
    public void InvalidCPLBadColor() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_b2e1ace2-9c7d-4c12-b2f7-24bde303869e-bad-color.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();
        
        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void CoreConstraintsSchemaFromApplicationIdentification() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_3714715a-af0c-4a89-9cc9-c99f61e7eb6d_CC-Namespaces.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotNull(imfCompositionPlaylist);
        // the namespace uri assumed based on the application identification
        Assert.assertEquals(imfCompositionPlaylist.getCoreConstraintsSchema(), CoreConstraints.NAMESPACE_IMF_2020);
        // a warning is raised when the assumed namespace does match the actual namespace, plus two "should be present"
        // warnings for the IAB soundfield descriptors' absent MCA Content / MCA Use Class (SMPTE ST 2067-201:2026, 5.10.3)
        Assert.assertEquals(logger.getErrors().size(), 4);
    }

    /**
     * Vertical (portrait) 1080x1920 image essence signaled with the 4K IMF Single Tile Lossy Profile
     * (Rsiz 0x0513, picture coding UL ...03010307 = 4K M3S1). ISO/IEC 15444-1:2024 Table A.51 limits the 4K IMF
     * profile only by upper bounds (Xsiz <= 4096, Ysiz <= 3112), so this resolution is permitted.
     */
    @Test
    public void VerticalHD4KProfileResolutionIsSupported() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_vertical_HD_IMF_Profile_4k_adfefa60-9dc2-4ec4-a878-6bb75809a58e.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("may not be supported")));
    }

    /**
     * Vertical (portrait) 2160x3840 image essence signaled with the 4K IMF Single Tile Lossy Profile.
     * The resolution exceeds both the max permitted height of App #2E 2021, and the max permitted height
     * of the J2K Profile.
     */
    @Test
    public void VerticalUHD4KProfileResolutionIsNotSupported() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_vertical_UHD_IMF_Profile_4k_adfefa60-9dc2-4ec4-a878-6bb75809a58e.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("Invalid combination")));
    }

    /**
     * Vertical 1080x1920 image essence signaled with the Broadcast Contribution Single Tile Profile Level 3
     * (Rsiz 0x0103). ST 2067-21 Table 5 permits Broadcast Contribution profiles up to 3840x2160, so this resolution
     * is within the profile.
     */
    @Test
    public void VerticalHDBroadcastProfileResolutionIsSupported() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2021/CPL_vertical_HD_BCP_3f6ac5f5-214f-4997-a159-95e8ee4aa2c9.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        Assert.assertEquals(logger.getErrors().size(), 0);
    }


}
